package ao.isptec.caderneta.controller;

import ao.isptec.caderneta.dao.ContactoDao;
import ao.isptec.caderneta.model.Contacto;
import ao.isptec.caderneta.util.Json;
import ao.isptec.caderneta.util.Sessao;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * POST /api/contactos   regista um contacto com o encarregado (só o Coordenador de turno)
 * Corpo: {"ocorrenciaId":3,"alunoId":1,"encarregadoId":2,"data":"2026-12-29","modo":"Telefone","resumo":"..."}
 * Os contactos consultam-se no histórico do aluno.
 */
public class ContactosController implements HttpHandler {

    private static final List<String> MODOS = List.of("Telefone", "Mensagem", "Reunião");
    private final ContactoDao dao = new ContactoDao();

    @Override
    public void handle(HttpExchange troca) throws IOException {
        try {
            if (!troca.getRequestURI().getPath().equals("/api/contactos")) {
                Json.erro(troca, 404, "Endereço não encontrado. Usa /api/contactos.");
            } else if (troca.getRequestMethod().equals("POST")) {
                criar(troca);
            } else {
                Json.erro(troca, 405, "Pedido não aceite. Usa POST em /api/contactos.");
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
        Contacto pedido = Json.ler(troca, Contacto.class);
        if (pedido == null || pedido.ocorrenciaId() == null || pedido.alunoId() == null) {
            Json.erro(troca, 400, "Não percebi os dados enviados. Faltam a ocorrência ou o aluno.");
            return;
        }
        LocalDate dia = dao.dataDaOcorrencia(pedido.ocorrenciaId(), pedido.alunoId());
        if (dia == null) {
            Json.erro(troca, 400, "Este aluno não esteve nesta ocorrência.");
            return;
        }
        Integer encarregadoId = pedido.encarregadoId();
        if (encarregadoId == null || !dao.eEncarregado(pedido.alunoId(), encarregadoId)) {
            Json.erro(troca, 400, "Escolhe quem foi contactado. Tem de ser um encarregado deste aluno, registado na página Alunos.");
            return;
        }
        LocalDate data = lerData(pedido.data());
        if (data == null || data.isBefore(dia) || data.isAfter(LocalDate.now())) {
            Json.erro(troca, 400, "A data do contacto é obrigatória. Tem de ficar entre o dia da ocorrência e hoje.");
            return;
        }
        // O null tem de ser visto antes do contains, porque List.of não aceita perguntas sobre null
        if (pedido.modo() == null || !MODOS.contains(pedido.modo())) {
            Json.erro(troca, 400, "Escolhe o modo de contacto: Telefone, Mensagem ou Reunião.");
            return;
        }
        String resumo = pedido.resumo() == null ? "" : pedido.resumo().trim();
        if (resumo.length() < 5 || resumo.length() > 2000) {
            Json.erro(troca, 400, "O resumo da conversa é obrigatório, com 5 a 2000 caracteres.");
            return;
        }
        int id = dao.criar(pedido.ocorrenciaId(), pedido.alunoId(), encarregadoId, data, pedido.modo(), resumo);
        Json.enviar(troca, 201, new Contacto(id, pedido.ocorrenciaId(), pedido.alunoId(), data.toString(),
                pedido.modo(), resumo, null, encarregadoId));
    }

    // Devolve a data, ou null se o texto estiver vazio ou mal escrito
    private LocalDate lerData(String texto) {
        if (texto == null) {
            return null;
        }
        try {
            return LocalDate.parse(texto.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}
