package ao.isptec.caderneta.dao;

import ao.isptec.caderneta.model.Utilizador;
import ao.isptec.caderneta.util.Conexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

// Guarda as sessões na tabela sessao. A hora é sempre a do MySQL (NOW())
public class SessaoDao {

    // Sem uso durante este tempo, a sessão deixa de valer
    private static final int MINUTOS_SEM_USO = 30;

    // Guarda uma sessão nova e aproveita para apagar as que já passaram do tempo
    public void criar(String codigo, int utilizadorId) throws SQLException {
        try (Connection ligacao = Conexao.abrir()) {
            try (PreparedStatement pedido = ligacao.prepareStatement(
                    "DELETE FROM sessao WHERE ultimo_uso <= NOW() - INTERVAL ? MINUTE")) {
                pedido.setInt(1, MINUTOS_SEM_USO);
                pedido.executeUpdate();
            }
            try (PreparedStatement pedido = ligacao.prepareStatement(
                    "INSERT INTO sessao (codigo, utilizador_id, ultimo_uso) VALUES (?, ?, NOW())")) {
                pedido.setString(1, codigo);
                pedido.setInt(2, utilizadorId);
                pedido.executeUpdate();
            }
        }
    }

    // Devolve o utilizador da sessão, ou null se ela não existir ou já tiver passado do tempo
    public Utilizador procurar(String codigo) throws SQLException {
        try (Connection ligacao = Conexao.abrir()) {
            // Primeiro marca o uso de agora. Uma sessão fora do tempo não é actualizada
            try (PreparedStatement pedido = ligacao.prepareStatement(
                    "UPDATE sessao SET ultimo_uso = NOW() WHERE codigo = ? "
                            + "AND ultimo_uso > NOW() - INTERVAL ? MINUTE")) {
                pedido.setString(1, codigo);
                pedido.setInt(2, MINUTOS_SEM_USO);
                pedido.executeUpdate();
            }
            try (PreparedStatement pedido = ligacao.prepareStatement(
                    "SELECT u.id, u.nome_utilizador, u.nome, u.perfil FROM sessao s "
                            + "JOIN utilizador u ON u.id = s.utilizador_id "
                            + "WHERE s.codigo = ? AND s.ultimo_uso > NOW() - INTERVAL ? MINUTE")) {
                pedido.setString(1, codigo);
                pedido.setInt(2, MINUTOS_SEM_USO);
                try (ResultSet linhas = pedido.executeQuery()) {
                    if (!linhas.next()) {
                        return null;
                    }
                    // A sessão não precisa do hash da palavra-passe, por isso vai null
                    return new Utilizador(linhas.getInt("id"), linhas.getString("nome_utilizador"),
                            linhas.getString("nome"), null, linhas.getString("perfil"));
                }
            }
        }
    }

    public void apagar(String codigo) throws SQLException {
        try (Connection ligacao = Conexao.abrir();
             PreparedStatement pedido = ligacao.prepareStatement("DELETE FROM sessao WHERE codigo = ?")) {
            pedido.setString(1, codigo);
            pedido.executeUpdate();
        }
    }
}
