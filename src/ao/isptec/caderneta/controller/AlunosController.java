package ao.isptec.caderneta.controller;

import ao.isptec.caderneta.dao.AlunoDao;
import ao.isptec.caderneta.dao.TurmaDao;
import ao.isptec.caderneta.model.Aluno;
import ao.isptec.caderneta.util.Json;
import ao.isptec.caderneta.util.Sessao;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

/**
 * GET  /api/alunos?turma=ID             lista os alunos de uma turma
 * GET  /api/alunos?turma=ID&nome=texto  o mesmo, só com os nomes que contêm o texto
 * POST /api/alunos                      regista um aluno
 */

public class AlunosController implements HttpHandler {

    private final AlunoDao alunoDao = new AlunoDao();
    private final TurmaDao turmaDao = new TurmaDao();

    @Override
    public void handle(HttpExchange troca) throws IOException {
        try {
            String metodo = troca.getRequestMethod();
            if (!troca.getRequestURI().getPath().equals("/api/alunos")) {
                Json.erro(troca, 404, "Endereço não encontrado. Usa /api/alunos.");
            } else if (metodo.equals("GET")) {
                listar(troca);
            } else if (metodo.equals("POST")) {
                criar(troca);
            } else {
                Json.erro(troca, 405, "Pedido não aceite. Usa GET ou POST em /api/alunos.");
            }
        } catch (SQLException e) {
            System.out.println("Erro na base de dados: " + e.getMessage());
            Json.erro(troca, 500, "Não foi possível falar com a base de dados. Tenta outra vez.");
        } finally {
            troca.close();
        }
    }

    private void listar(HttpExchange troca) throws IOException, SQLException {
        
        if (Sessao.exigir(troca) == null) {
            return;
        }
        
        Map<String, String> parametros = lerParametros(troca.getRequestURI().getRawQuery());
         
        int turmaId;
        try {
            turmaId = Integer.parseInt(parametros.get("turma"));
        } catch (NumberFormatException e) {
            Json.erro(troca, 400, "Indica a turma no endereço, com o número dela. Exemplo: /api/alunos?turma=1.");
            return;
        }
        if (!turmaDao.existe(turmaId)) {
            Json.erro(troca, 400, "Esta turma não existe. Escolhe uma turma da lista.");
            return;
        }
        Json.enviar(troca, 200, alunoDao.listar(turmaId, parametros.get("nome")));
    }

    private void criar(HttpExchange troca) throws IOException, SQLException {
        
        
        if (Sessao.exigir(troca, "Coordenador de turno") == null) {
            return;
        }
       
       
        Aluno pedido = Json.ler(troca, Aluno.class);
        if (pedido == null) {
            Json.erro(troca, 400, "Não percebi os dados enviados. Envia um JSON com numeroProcesso, nome e turmaId.");
            return;
        }
        if (vazio(pedido.numeroProcesso()) || pedido.numeroProcesso().trim().length() > 20) {
            Json.erro(troca, 400, "O número de processo é obrigatório e tem no máximo 20 caracteres.");
            return;
        }
        if (vazio(pedido.nome()) || pedido.nome().trim().length() > 100) {
            Json.erro(troca, 400, "O nome do aluno é obrigatório e tem no máximo 100 caracteres.");
            return;
        }
        if (pedido.turmaId() == null || !turmaDao.existe(pedido.turmaId())) {
            Json.erro(troca, 400, "A turma é obrigatória e tem de existir. Escolhe uma turma da lista.");
            return;
        }
        String numero = pedido.numeroProcesso().trim();
        if (alunoDao.existeNumeroProcesso(numero)) {
            Json.erro(troca, 400, "Já existe um aluno com este número de processo. Confirma o número.");
            return;
        }
        Aluno novo = new Aluno(null, numero, pedido.nome().trim(), pedido.turmaId());
        Json.enviar(troca, 201, alunoDao.criar(novo));
    }

    // Transforma "turma=1&nome=Jo%C3%A3o" num mapa: turma -> 1, nome -> João com o slip que aprendi com o mano Sofrimento
    private Map<String, String> lerParametros(String consulta) {
        Map<String, String> mapa = new HashMap<>();
        if (consulta == null) {
            return mapa;
        }
        for (String par : consulta.split("&")) {
            String[] partes = par.split("=", 2);
            if (partes.length == 2) {
                mapa.put(URLDecoder.decode(partes[0], StandardCharsets.UTF_8),
                        URLDecoder.decode(partes[1], StandardCharsets.UTF_8));
            }
        }
        return mapa;
    }

    private boolean vazio(String texto) {
        return texto == null || texto.isBlank();
    }
}
