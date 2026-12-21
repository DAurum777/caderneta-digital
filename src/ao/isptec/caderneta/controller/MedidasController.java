package ao.isptec.caderneta.controller;

import ao.isptec.caderneta.dao.MedidaDao;
import ao.isptec.caderneta.model.Medida;
import ao.isptec.caderneta.util.Json;
import ao.isptec.caderneta.util.Sessao;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * POST /api/medidas      regista uma medida (só o Coordenador de turno)
 * PUT  /api/medidas/ID   muda o estado de uma medida (só o Coordenador de turno)
 * Corpo do POST: {"ocorrenciaId":3,"alunoId":1,"descricao":"..."}
 * Corpo do PUT:  {"estado":"Cumprida"}
 */
public class MedidasController implements HttpHandler {

    private static final List<String> ESTADOS = List.of("Pendente", "Cumprida");
    private final MedidaDao dao = new MedidaDao();

    @Override
    public void handle(HttpExchange troca) throws IOException {
        try {
            String metodo = troca.getRequestMethod();
            // O que vem depois de /api/medidas: vazio, ou /3 (o id da medida)
            String resto = troca.getRequestURI().getPath().substring("/api/medidas".length());

            if (resto.isEmpty() && metodo.equals("POST")) {
                criar(troca);
            } else if (resto.matches("/\\d{1,9}") && metodo.equals("PUT")) {
                mudarEstado(troca, Integer.parseInt(resto.substring(1)));
            } else {
                Json.erro(troca, 405, "Pedido não aceite. Usa POST em /api/medidas, ou PUT em /api/medidas/ID.");
            }
        } catch (SQLException e) {
            System.out.println("Erro na base de dados: " + e.getMessage());
            Json.erro(troca, 500, "Não foi possível falar com a base de dados. Tenta outra vez.");
        } finally {
            troca.close();
        }
    }

    private void criar(HttpExchange troca) throws IOException, SQLException {
        // Só o Coordenador de turno regista. Se falhar, o Sessao já respondeu 401 ou 403
        if (Sessao.exigir(troca, "Coordenador de turno") == null) {
            return;
        }

        Medida pedido = Json.ler(troca, Medida.class);
        if (pedido == null) {
            Json.erro(troca, 400, "Não percebi os dados enviados. Envia um JSON com ocorrenciaId, alunoId e descricao.");
            return;
        }
        if (pedido.ocorrenciaId() == null || pedido.alunoId() == null) {
            Json.erro(troca, 400, "Escolhe a ocorrência e o aluno da medida. Faltam o ocorrenciaId ou o alunoId.");
            return;
        }
        String descricao = pedido.descricao() == null ? "" : pedido.descricao().trim();
        if (descricao.length() < 5 || descricao.length() > 2000) {
            Json.erro(troca, 400, "A descrição da medida é obrigatória. Escreve pelo menos uma frase curta, com 5 a 2000 caracteres.");
            return;
        }
        if (!dao.alunoEstaNaOcorrencia(pedido.ocorrenciaId(), pedido.alunoId())) {
            Json.erro(troca, 400, "Este aluno não esteve nesta ocorrência. Confirma o número da ocorrência e o do aluno.");
            return;
        }

        Json.enviar(troca, 201, dao.criar(pedido.ocorrenciaId(), pedido.alunoId(), descricao, LocalDate.now()));
    }

    private void mudarEstado(HttpExchange troca, int id) throws IOException, SQLException {
        if (Sessao.exigir(troca, "Coordenador de turno") == null) {
            return;
        }

        Medida pedido = Json.ler(troca, Medida.class);
        // O null tem de ser visto antes do contains, porque List.of não aceita perguntas sobre null
        if (pedido == null || pedido.estado() == null || !ESTADOS.contains(pedido.estado())) {
            Json.erro(troca, 400, "O estado é obrigatório e tem de ser Pendente ou Cumprida. Escreve um destes dois, tal como está aqui.");
            return;
        }
        Medida actual = dao.buscar(id);
        if (actual == null) {
            Json.erro(troca, 404, "Esta medida não existe. Confirma o número da medida.");
            return;
        }

        dao.mudarEstado(id, pedido.estado());
        Json.enviar(troca, 200, new Medida(actual.id(), actual.ocorrenciaId(), actual.alunoId(),
                actual.descricao(), pedido.estado(), actual.data()));
    }
}