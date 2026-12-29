package ao.isptec.caderneta.controller;

import ao.isptec.caderneta.dao.ResumoDao;
import ao.isptec.caderneta.util.Json;
import ao.isptec.caderneta.util.Sessao;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * GET /api/resumo?de=2026-12-01&ate=2026-12-31
 *     devolve, por turma, as ocorrências do período. Os três perfis consultam.
 */
public class ResumoController implements HttpHandler {

    private final ResumoDao dao = new ResumoDao();

    @Override
    public void handle(HttpExchange troca) throws IOException {
        try {
            if (!troca.getRequestURI().getPath().equals("/api/resumo")) {
                Json.erro(troca, 404, "Endereço não encontrado. Usa /api/resumo.");
            } else if (troca.getRequestMethod().equals("GET")) {
                consultar(troca);
            } else {
                Json.erro(troca, 405, "Pedido não aceite. Usa GET em /api/resumo.");
            }
        } catch (SQLException e) {
            System.out.println("Erro na base de dados: " + e.getMessage());
            Json.erro(troca, 500, "Não foi possível falar com a base de dados. Tenta outra vez.");
        } finally {
            troca.close();
        }
    }

    private void consultar(HttpExchange troca) throws IOException, SQLException {
        if (Sessao.exigir(troca) == null) {
            return;
        }

        String consulta = troca.getRequestURI().getRawQuery();
        LocalDate de;
        LocalDate ate;
        try {
            de = LocalDate.parse(valorDe(consulta, "de"));
            ate = LocalDate.parse(valorDe(consulta, "ate"));
        } catch (DateTimeParseException e) {
            Json.erro(troca, 400, "Escolhe a data de início e a data de fim.");
            return;
        }
        if (de.isAfter(ate)) {
            Json.erro(troca, 400, "A data de início não fica depois da data de fim.");
            return;
        }

        Json.enviar(troca, 200, dao.porTurma(de, ate));
    }

    // Procura o valor de um nome no endereço. Devolve texto vazio se não vier
    private String valorDe(String consulta, String nome) {
        if (consulta != null) {
            for (String par : consulta.split("&")) {
                if (par.startsWith(nome + "=")) {
                    return par.substring(nome.length() + 1);
                }
            }
        }
        return "";
    }
}
