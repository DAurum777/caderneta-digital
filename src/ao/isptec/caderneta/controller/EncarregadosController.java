package ao.isptec.caderneta.controller;

import ao.isptec.caderneta.dao.EncarregadoDao;
import ao.isptec.caderneta.dao.OcorrenciaDao;
import ao.isptec.caderneta.model.Encarregado;
import ao.isptec.caderneta.util.Json;
import ao.isptec.caderneta.util.Sessao;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * GET  /api/encarregados   lista os encarregados e os alunos de cada um
 * POST /api/encarregados   regista um encarregado e associa alunos (só o Coordenador de turno)
 * Corpo: {"nome":"...","contacto":"923000000","alunoIds":[1,2]}
 * Para associar um encarregado que já existe: {"id":3,"alunoIds":[4]}
 */
public class EncarregadosController implements HttpHandler {

    private final EncarregadoDao dao = new EncarregadoDao();
    private final OcorrenciaDao ocorrenciaDao = new OcorrenciaDao();

    @Override
    public void handle(HttpExchange troca) throws IOException {
        try {
            String metodo = troca.getRequestMethod();
            if (!troca.getRequestURI().getPath().equals("/api/encarregados")) {
                Json.erro(troca, 404, "Endereço não encontrado. Usa /api/encarregados.");
            } else if (metodo.equals("GET")) {
                if (Sessao.exigir(troca) != null) {
                    Json.enviar(troca, 200, dao.listar());
                }
            } else if (metodo.equals("POST")) {
                guardar(troca);
            } else {
                Json.erro(troca, 405, "Pedido não aceite. Usa GET ou POST em /api/encarregados.");
            }
        } catch (SQLException e) {
            System.out.println("Erro na base de dados: " + e.getMessage());
            Json.erro(troca, 500, "Não foi possível falar com a base de dados. Tenta outra vez.");
        } finally {
            troca.close();
        }
    }

    private void guardar(HttpExchange troca) throws IOException, SQLException {
        if (Sessao.exigir(troca, "Coordenador de turno") == null) {
            return;
        }
        Encarregado pedido = Json.ler(troca, Encarregado.class);
        if (pedido == null) {
            Json.erro(troca, 400, "Não percebi os dados enviados. Envia um JSON com nome, contacto e alunoIds.");
            return;
        }
        List<Integer> ids = pedido.alunoIds();
        if (ids == null || ids.isEmpty() || ids.size() > 100 || ids.contains(null)) {
            Json.erro(troca, 400, "Escolhe pelo menos um aluno.");
            return;
        }
        List<Integer> alunos = ids.stream().distinct().toList();
        if (ocorrenciaDao.contarAlunos(alunos) != alunos.size()) {
            Json.erro(troca, 400, "Há alunos que não existem. Escolhe só alunos da lista.");
            return;
        }

        String nome = pedido.nome() == null ? "" : pedido.nome().trim();
        String contacto = pedido.contacto() == null ? "" : pedido.contacto().trim();
        if (pedido.id() != null) {
            if (!dao.existe(pedido.id())) {
                Json.erro(troca, 400, "Este encarregado não existe. Escolhe um da lista.");
                return;
            }
        } else {
            if (nome.length() < 2 || nome.length() > 100) {
                Json.erro(troca, 400, "O nome do encarregado é obrigatório, com 2 a 100 caracteres.");
                return;
            }
            // Tiramos os espaços e contamos: 9 algarismos, com +244 à frente se quiserem
            if (contacto.length() > 20 || !contacto.replace(" ", "").matches("(\\+244)?[0-9]{9}")) {
                Json.erro(troca, 400, "O contacto tem de ter 9 algarismos. Exemplo: 923 000 000 ou +244 923 000 000.");
                return;
            }
        }
        int id = dao.guardar(pedido.id(), nome, contacto, alunos);
        Json.enviar(troca, 201, new Encarregado(id, nome, contacto, alunos));
    }
}
