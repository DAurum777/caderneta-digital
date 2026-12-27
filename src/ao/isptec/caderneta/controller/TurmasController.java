package ao.isptec.caderneta.controller;

import ao.isptec.caderneta.dao.TurmaDao;
import ao.isptec.caderneta.model.Turma;
import ao.isptec.caderneta.util.Json;
import ao.isptec.caderneta.util.Sessao;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * GET  /api/turmas       lista as turmas
 * POST /api/turmas       cria uma turma
 * PUT  /api/turmas/ID    edita uma turma
 */
public class TurmasController implements HttpHandler {

    private static final List<String> TURNOS = List.of("Manhã", "Tarde", "Noite");
    private final TurmaDao dao = new TurmaDao();

    @Override
    public void handle(HttpExchange troca) throws IOException {
        try {
            String metodo = troca.getRequestMethod();
            // O que vem depois de /api/turmas: vazio, ou /3 (o id da turma)
            String resto = troca.getRequestURI().getPath().substring("/api/turmas".length());

            if (resto.isEmpty() && metodo.equals("GET")) {
                // Qualquer perfil que entrou pode ver as turmas
                if (Sessao.exigir(troca) != null) {
                    Json.enviar(troca, 200, dao.listar());
                }
            } else if (resto.isEmpty() && metodo.equals("POST")) {
                criar(troca);
            } else if (resto.matches("/\\d{1,9}") && metodo.equals("PUT")) {
                editar(troca, Integer.parseInt(resto.substring(1)));
            } else {
                Json.erro(troca, 405, "Pedido não aceite. Usa GET ou POST em /api/turmas, ou PUT em /api/turmas/ID.");
            }
        } catch (SQLException e) {
            System.out.println("Erro na base de dados: " + e.getMessage());
            Json.erro(troca, 500, "Não foi possível falar com a base de dados. Tenta outra vez.");
        } finally {
            troca.close();
        }
    }

    private void criar(HttpExchange troca) throws IOException, SQLException {
        if (Sessao.exigir(troca, "Administrador") == null) {
            return;
        }
        Turma pedido = Json.ler(troca, Turma.class);
        String erro = validar(pedido);
        if (erro != null) {
            Json.erro(troca, 400, erro);
            return;
        }
        Json.enviar(troca, 201, dao.criar(limpar(pedido)));
    }

    private void editar(HttpExchange troca, int id) throws IOException, SQLException {
        if (Sessao.exigir(troca, "Administrador") == null) {
            return;
        }
        Turma pedido = Json.ler(troca, Turma.class);
        String erro = validar(pedido);
        if (erro != null) {
            Json.erro(troca, 400, erro);
            return;
        }
        if (!dao.existe(id)) {
            Json.erro(troca, 404, "Esta turma não existe. Confirma o número da turma.");
            return;
        }
        Turma limpa = limpar(pedido);
        dao.editar(id, limpa);
        Json.enviar(troca, 200, new Turma(id, limpa.nome(), limpa.turno(), limpa.curso(), limpa.classe()));
    }

    // Devolve o texto do erro, ou null se os dados estiverem certos
    private String validar(Turma t) {
        if (t == null) {
            return "Não percebi os dados enviados. Envia um JSON com nome, turno, curso e classe.";
        }
        if (vazio(t.nome()) || t.nome().trim().length() > 50) {
            return "O nome da turma é obrigatório e tem no máximo 50 caracteres. Escreve, por exemplo, 10A.";
        }
        // O turno em falta tem de ser visto antes do contains, porque List.of não aceita perguntas sobre null
        if (vazio(t.turno())) {
            return "O turno é obrigatório. Escolhe Manhã, Tarde ou Noite.";
        }
        if (!TURNOS.contains(t.turno())) {
            return "O turno tem de ser Manhã, Tarde ou Noite. Escreve um destes três, tal como está aqui.";
        }
        if (vazio(t.curso()) || t.curso().trim().length() > 100) {
            return "O curso é obrigatório e tem no máximo 100 caracteres.";
        }
        if (vazio(t.classe()) || t.classe().trim().length() > 20) {
            return "A classe é obrigatória e tem no máximo 20 caracteres. Escreve, por exemplo, 10.ª.";
        }
        return null;
    }

    // Tira os espaços do princípio e do fim. O id nunca vem do cliente
    private Turma limpar(Turma t) {
        return new Turma(null, t.nome().trim(), t.turno(), t.curso().trim(), t.classe().trim());
    }

    private boolean vazio(String texto) {
        return texto == null || texto.isBlank();
    }
}
