package ao.isptec.caderneta.dao;

import ao.isptec.caderneta.model.Utilizador;
import ao.isptec.caderneta.util.Conexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

// Le utilizadores da tabela utilizador
public class UtilizadorDao {

    // Procura um utilizador pelo nome de utilizador. Devolve null se ele nao existir
    public Utilizador procurarPorNome(String nomeUtilizador) throws SQLException {
        String sql = "SELECT id, nome_utilizador, nome, palavra_passe_hash, perfil "
                + "FROM utilizador WHERE nome_utilizador = ?";

        try (Connection ligacao = Conexao.abrir();
             PreparedStatement pedido = ligacao.prepareStatement(sql)) {
            pedido.setString(1, nomeUtilizador);

            try (ResultSet resultado = pedido.executeQuery()) {
                if (!resultado.next()) {
                    return null;
                }
                return new Utilizador(
                        resultado.getInt("id"),
                        resultado.getString("nome_utilizador"),
                        resultado.getString("nome"),
                        resultado.getString("palavra_passe_hash"),
                        resultado.getString("perfil"));
            }
        }
    }
}
