package ao.isptec.caderneta.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.Reader;
import java.nio.charset.StandardCharsets;

// Ajuda os controladores a ler e a enviar JSON
public class Json {

    // O Gson não guarda estado, por isso usamos um só para o programa todo.
    // disableHtmlEscaping evita que o Gson troque o sinal = por \u003d nas mensagens de erro
    private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().create();

    // Forma do erro: {"erro": "texto"}
    private record Erro(String erro) {
    }

    // Envia um objecto (ou uma lista) como JSON, com o código HTTP pedido
    public static void enviar(HttpExchange troca, int codigo, Object objecto) throws IOException {
        byte[] bytes = GSON.toJson(objecto).getBytes(StandardCharsets.UTF_8);
        troca.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        troca.sendResponseHeaders(codigo, bytes.length);
        try (OutputStream saida = troca.getResponseBody()) {
            saida.write(bytes);
        }
    }

    // Envia um erro no formato combinado
    public static void erro(HttpExchange troca, int codigo, String mensagem) throws IOException {
        enviar(troca, codigo, new Erro(mensagem));
    }

    // Lê o corpo do pedido e converte-o para o tipo pedido. Devolve null se o JSON for inválido ou vier vazio
    public static <T> T ler(HttpExchange troca, Class<T> tipo) throws IOException {
        try (Reader leitor = new InputStreamReader(troca.getRequestBody(), StandardCharsets.UTF_8)) {
            return GSON.fromJson(leitor, tipo);
        } catch (JsonParseException e) {
            return null;
        }
    }
}
