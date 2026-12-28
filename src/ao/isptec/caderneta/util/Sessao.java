package ao.isptec.caderneta.util;

import ao.isptec.caderneta.dao.SessaoDao;
import ao.isptec.caderneta.model.Utilizador;
import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.security.SecureRandom;
import java.sql.SQLException;
import java.util.Base64;
import java.util.List;

// Guarda quem entrou. Cada sessao e um codigo aleatorio ligado a um utilizador.
// As sessoes ficam na base de dados e expiram ao fim de um tempo sem uso
public class Sessao {

    private static final String COOKIE = "sessao";
    private static final SessaoDao DAO = new SessaoDao();
    private static final SecureRandom ALEATORIO = new SecureRandom();

    // Cria a sessao: gera o codigo, guarda o utilizador e manda o cookie ao browser
    public static void criar(HttpExchange troca, Utilizador utilizador) throws SQLException {
        byte[] bytes = new byte[32];
        ALEATORIO.nextBytes(bytes);
        String codigo = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

        DAO.criar(codigo, utilizador.getId());

        troca.getResponseHeaders().add("Set-Cookie",
                COOKIE + "=" + codigo + "; HttpOnly; Path=/; SameSite=Strict");
    }

    // Termina a sessao: apaga o codigo da lista e manda o browser esquecer o cookie
    public static void terminar(HttpExchange troca) throws SQLException {
        String codigo = lerCodigo(troca);
        if (codigo != null) {
            DAO.apagar(codigo);
        }
        troca.getResponseHeaders().add("Set-Cookie",
                COOKIE + "=; HttpOnly; Path=/; SameSite=Strict; Max-Age=0");
    }

    // Garante que ha sessao e que o perfil tem acesso.
    // Sem perfis na chamada, qualquer utilizador que entrou serve.
    // Se falhar, responde 401, 403 ou 500 e devolve null: quem chama so tem de fazer return
    public static Utilizador exigir(HttpExchange troca, String... perfis) throws IOException {
        Utilizador utilizador = null;
        String codigo = lerCodigo(troca);
        if (codigo != null) {
            try {
                utilizador = DAO.procurar(codigo);
            } catch (SQLException e) {
                System.out.println("Erro na base de dados: " + e.getMessage());
                Json.erro(troca, 500, "Não foi possível falar com a base de dados. Tenta outra vez.");
                return null;
            }
        }
        if (utilizador == null) {
            Json.erro(troca, 401, "Ainda não entraste. Entra com o teu utilizador e a tua palavra-passe.");
            return null;
        }
        if (perfis.length > 0 && !List.of(perfis).contains(utilizador.getPerfil())) {
            Json.erro(troca, 403, "O teu perfil não tem acesso a esta ação. Entra com outro perfil ou fala com o Administrador.");
            return null;
        }
        return utilizador;
    }

    // Procura o valor do cookie sessao no cabecalho Cookie do pedido
    private static String lerCodigo(HttpExchange troca) {
        List<String> cabecalhos = troca.getRequestHeaders().get("Cookie");
        if (cabecalhos == null) {
            return null;
        }
        for (String cabecalho : cabecalhos) {
            for (String par : cabecalho.split(";")) {
                String[] partes = par.trim().split("=", 2);
                if (partes.length == 2 && partes[0].equals(COOKIE)) {
                    return partes[1];
                }
            }
        }
        return null;
    }
}