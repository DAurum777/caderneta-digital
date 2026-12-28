package ao.isptec.caderneta.dao;

import ao.isptec.caderneta.util.Conexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

// Conta as entradas falhadas de cada nome de utilizador, na tabela tentativa
public class TentativaDao {

    private static final int MAXIMO_DE_FALHAS = 5;
    private static final int MINUTOS_DE_ESPERA = 5;

    // Quantos segundos faltam para este nome poder tentar outra vez. Devolve 0 se já pode
    public int segundosDeEspera(String nome) throws SQLException {
        String sql = "SELECT TIMESTAMPDIFF(SECOND, NOW(), bloqueado_ate) FROM tentativa "
                + "WHERE nome_utilizador = ? AND bloqueado_ate > NOW()";
        try (Connection ligacao = Conexao.abrir();
             PreparedStatement pedido = ligacao.prepareStatement(sql)) {
            pedido.setString(1, nome);
            try (ResultSet linhas = pedido.executeQuery()) {
                return linhas.next() ? linhas.getInt(1) : 0;
            }
        }
    }

    // Soma uma falha. À quinta, bloqueia o nome e volta a contar do zero
    public void registarFalha(String nome) throws SQLException {
        try (Connection ligacao = Conexao.abrir()) {
            try (PreparedStatement pedido = ligacao.prepareStatement(
                    "INSERT INTO tentativa (nome_utilizador, falhas) VALUES (?, 1) "
                            + "ON DUPLICATE KEY UPDATE falhas = falhas + 1")) {
                pedido.setString(1, nome);
                pedido.executeUpdate();
            }
            try (PreparedStatement pedido = ligacao.prepareStatement(
                    "UPDATE tentativa SET bloqueado_ate = NOW() + INTERVAL ? MINUTE, falhas = 0 "
                            + "WHERE nome_utilizador = ? AND falhas >= ?")) {
                pedido.setInt(1, MINUTOS_DE_ESPERA);
                pedido.setString(2, nome);
                pedido.setInt(3, MAXIMO_DE_FALHAS);
                pedido.executeUpdate();
            }
        }
    }

    // Depois de uma entrada certa, as falhas antigas deixam de contar
    public void limpar(String nome) throws SQLException {
        try (Connection ligacao = Conexao.abrir();
             PreparedStatement pedido = ligacao.prepareStatement(
                     "DELETE FROM tentativa WHERE nome_utilizador = ?")) {
            pedido.setString(1, nome);
            pedido.executeUpdate();
        }
    }
}
