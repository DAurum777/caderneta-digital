package ao.isptec.caderneta.util;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/** Envia ficheiros da pasta indicada (o frontend). O endereço "/" abre o index.html. */
public class Estaticos implements HttpHandler {

    private final Path base;

    public Estaticos(String pasta) {
        this.base = Paths.get(pasta).toAbsolutePath().normalize();
    }

    @Override
    public void handle(HttpExchange troca) throws IOException {
        String caminho = troca.getRequestURI().getPath();
        if (caminho.equals("/")) {
            caminho = "/index.html";
        }

        Path ficheiro = base.resolve(caminho.substring(1)).normalize();

        // Impede pedidos como /../segredo que saem da pasta do frontend
        if (!ficheiro.startsWith(base) || !Files.isRegularFile(ficheiro)) {
            troca.sendResponseHeaders(404, -1);
            troca.close();
            return;
        }

        byte[] bytes = Files.readAllBytes(ficheiro);
        troca.getResponseHeaders().set("Content-Type", tipoDe(ficheiro.toString()));
        troca.sendResponseHeaders(200, bytes.length);
        try (OutputStream saida = troca.getResponseBody()) {
            saida.write(bytes);
        }
    }

    private String tipoDe(String nome) {
        if (nome.endsWith(".html")) return "text/html; charset=utf-8";
        if (nome.endsWith(".css")) return "text/css; charset=utf-8";
        if (nome.endsWith(".js")) return "text/javascript; charset=utf-8";
        if (nome.endsWith(".json")) return "application/json; charset=utf-8";
        if (nome.endsWith(".png")) return "image/png";
        if (nome.endsWith(".jpg") || nome.endsWith(".jpeg")) return "image/jpeg";
        if (nome.endsWith(".svg")) return "image/svg+xml";
        return "application/octet-stream";
    }
}
