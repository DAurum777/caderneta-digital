package ao.isptec.caderneta.controller;

import ao.isptec.caderneta.dao.AlunoDao;
import ao.isptec.caderneta.dao.ContactoDao;
import ao.isptec.caderneta.dao.MedidaDao;
import ao.isptec.caderneta.dao.OcorrenciaDao;
import ao.isptec.caderneta.model.Aluno;
import ao.isptec.caderneta.model.Contacto;
import ao.isptec.caderneta.model.Historico;
import ao.isptec.caderneta.model.Medida;
import ao.isptec.caderneta.util.Json;
import ao.isptec.caderneta.util.Sessao;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.List;

/**
 * GET /api/historico?aluno=ID   devolve o aluno e as ocorrências em que ele entrou,
 *                               da mais recente para a mais antiga. Os três perfis consultam.
 */
public class HistoricoController implements HttpHandler {

    private final AlunoDao alunoDao = new AlunoDao();
    private final OcorrenciaDao ocorrenciaDao = new OcorrenciaDao();
    private final MedidaDao medidaDao = new MedidaDao();
    private final ContactoDao contactoDao = new ContactoDao();

    @Override
    public void handle(HttpExchange troca) throws IOException {
        try {
            if (!troca.getRequestURI().getPath().equals("/api/historico")) {
                Json.erro(troca, 404, "Endereço não encontrado. Usa /api/historico?aluno=ID.");
            } else if (troca.getRequestMethod().equals("GET")) {
                consultar(troca);
            } else {
                Json.erro(troca, 405, "Pedido não aceite. Usa GET em /api/historico.");
            }
        } catch (SQLException e) {
            System.out.println("Erro na base de dados: " + e.getMessage());
            Json.erro(troca, 500, "Não foi possível falar com a base de dados. Tenta outra vez.");
        } finally {
            troca.close();
        }
    }

    private void consultar(HttpExchange troca) throws IOException, SQLException {

        // Sem perfis na chamada: os três perfis consultam. Sem sessão, responde 401
        if (Sessao.exigir(troca) == null) {
            return;
        }

        int alunoId;
        try {
            alunoId = Integer.parseInt(lerAluno(troca.getRequestURI().getRawQuery()));
        } catch (NumberFormatException e) {
            Json.erro(troca, 400, "Indica o aluno no endereço, com o número dele. Exemplo: /api/historico?aluno=1.");
            return;
        }

        Aluno aluno = alunoDao.buscar(alunoId);
        if (aluno == null) {
            Json.erro(troca, 404, "Este aluno não existe. Escolhe um aluno da lista.");
            return;
        }
        List<Medida> medidas = medidaDao.listarPorAluno(alunoId);
        List<Contacto> contactos = contactoDao.listarPorAluno(alunoId);
        Json.enviar(troca, 200, new Historico(aluno, ocorrenciaDao.listarPorAluno(alunoId, medidas, contactos)));
    }

    // Procura o valor de "aluno" em "aluno=3". Devolve null se não vier
    private String lerAluno(String consulta) {
        if (consulta == null) {
            return null;
        }
        for (String par : consulta.split("&")) {
            String[] partes = par.split("=", 2);
            if (partes.length == 2 && URLDecoder.decode(partes[0], StandardCharsets.UTF_8).equals("aluno")) {
                return URLDecoder.decode(partes[1], StandardCharsets.UTF_8);
            }
        }
        return null;
    }
}
