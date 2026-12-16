package ao.isptec.caderneta.controller;

import ao.isptec.caderneta.util.Conexao;
import java.sql.Connection;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/**
 * GET /api/saude
 * Serve para confirmar que o backend está a funcionar, que o frontend o consegue chamar e que a base de dados responde.
 */
public class SaudeController implements HttpHandler {

    @Override
    public void handle(HttpExchange troca) throws IOException {
        if (!troca.getRequestMethod().equals("GET")) {
            troca.sendResponseHeaders(405, -1);
            troca.close();
            return;
        }

        // tenta abrir uma ligação à base de dados e se falhar o servidor continua a funcionar
        String baseDeDados;
        try (Connection ligacao = Conexao.abrir()) {
            baseDeDados = ligacao.isValid(2) ? "ok" : "erro";
        } catch (Exception e) {
            baseDeDados = "erro";
            System.out.println("Base de dados: " + e.getMessage());
        }

        String json = "{\"estado\":\"ok\",\"baseDeDados\":\"" + baseDeDados + "\"}";
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        troca.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        troca.sendResponseHeaders(200, bytes.length);
        try (OutputStream saida = troca.getResponseBody()) {
            saida.write(bytes);
        }
    }
}
