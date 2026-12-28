package ao.isptec.caderneta.controller;

import ao.isptec.caderneta.dao.TentativaDao;
import ao.isptec.caderneta.dao.UtilizadorDao;
import ao.isptec.caderneta.model.Utilizador;
import ao.isptec.caderneta.util.Hash;
import ao.isptec.caderneta.util.Json;
import ao.isptec.caderneta.util.Sessao;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

/**
 * POST /api/entrar   entra com nomeUtilizador e palavraPasse
 * GET  /api/eu       diz quem esta com a sessao aberta
 * POST /api/sair     termina a sessao
 */
public class EntrarController implements HttpHandler {

    // Os dados que o browser envia ao entrar
    private record Pedido(String nomeUtilizador, String palavraPasse) {
    }

    // Os dados que o servidor devolve. Nunca levam o hash da palavra-passe
    private record Eu(String nome, String perfil) {
    }

    private final UtilizadorDao dao = new UtilizadorDao();
    private final TentativaDao tentativas = new TentativaDao();

    @Override
    public void handle(HttpExchange troca) throws IOException {
        try {
            String caminho = troca.getRequestURI().getPath();
            String metodo = troca.getRequestMethod();

            if (caminho.equals("/api/entrar")) {
                if (metodo.equals("POST")) {
                    entrar(troca);
                } else {
                    Json.erro(troca, 405, "Pedido não aceite. Usa POST em /api/entrar.");
                }
            } else if (caminho.equals("/api/eu")) {
                if (metodo.equals("GET")) {
                    eu(troca);
                } else {
                    Json.erro(troca, 405, "Pedido não aceite. Usa GET em /api/eu.");
                }
            } else if (caminho.equals("/api/sair")) {
                if (metodo.equals("POST")) {
                    sair(troca);
                } else {
                    Json.erro(troca, 405, "Pedido não aceite. Usa POST em /api/sair.");
                }
            } else {
                Json.erro(troca, 404, "Endereço não encontrado. Usa /api/entrar, /api/eu ou /api/sair.");
            }
        } catch (SQLException e) {
            System.out.println("Erro na base de dados: " + e.getMessage());
            Json.erro(troca, 500, "Não foi possível falar com a base de dados. Tenta outra vez.");
        } finally {
            troca.close();
        }
    }

    private void entrar(HttpExchange troca) throws IOException, SQLException {
        Pedido pedido = Json.ler(troca, Pedido.class);
        if (pedido == null || vazio(pedido.nomeUtilizador()) || vazio(pedido.palavraPasse())) {
            Json.erro(troca, 400, "Faltam dados. Envia um JSON com nomeUtilizador e palavraPasse, os dois preenchidos.");
            return;
        }

        String nome = pedido.nomeUtilizador().trim();
        // Um nome maior do que a coluna da base de dados nunca existe
        if (nome.length() > 50) {
            Json.erro(troca, 401, "Utilizador ou palavra-passe errados. Confirma os dados e tenta outra vez.");
            return;
        }
        // Com o nome bloqueado, nem sequer conferimos a palavra-passe
        int espera = tentativas.segundosDeEspera(nome);
        if (espera > 0) {
            int minutos = (espera + 59) / 60;
            Json.erro(troca, 429, "Falhaste 5 vezes. Espera " + minutos + " min e tenta outra vez.");
            return;
        }

        Utilizador utilizador = dao.procurarPorNome(nome);
        // A mesma mensagem para utilizador inexistente e palavra-passe errada: nao dizemos qual dos dois falhou
        if (utilizador == null || !palavraCerta(pedido.palavraPasse(), utilizador.getPalavraPasseHash())) {
            tentativas.registarFalha(nome);
            Json.erro(troca, 401, "Utilizador ou palavra-passe errados. Confirma os dados e tenta outra vez.");
            return;
        }

        tentativas.limpar(nome);
        Sessao.criar(troca, utilizador);
        Json.enviar(troca, 200, new Eu(utilizador.getNome(), utilizador.getPerfil()));
    }

    private void eu(HttpExchange troca) throws IOException {
        Utilizador utilizador = Sessao.exigir(troca);
        if (utilizador == null) {
            return;
        }
        Json.enviar(troca, 200, new Eu(utilizador.getNome(), utilizador.getPerfil()));
    }

    private void sair(HttpExchange troca) throws IOException, SQLException {
        Sessao.terminar(troca);
        Json.enviar(troca, 200, Map.of("mensagem", "Saíste da aplicação."));
    }

    // Confere a palavra-passe com o hash guardado. Se o hash estiver estragado, conta como errada
    private boolean palavraCerta(String palavraPasse, String guardado) {
        try {
            return Hash.conferir(palavraPasse, guardado);
        } catch (Exception e) {
            System.out.println("Erro ao conferir a palavra-passe: " + e.getMessage());
            return false;
        }
    }

    private boolean vazio(String texto) {
        return texto == null || texto.isBlank();
    }
}
