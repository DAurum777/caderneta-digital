package ao.isptec.caderneta.dao;

import ao.isptec.caderneta.model.Turma;
import ao.isptec.caderneta.util.Conexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

// Todas as consultas à tabela turma
public class TurmaDao {

    public List<Turma> listar() throws SQLException {
        List<Turma> turmas = new ArrayList<>();
        String sql = "SELECT id, nome, turno, curso, classe FROM turma ORDER BY nome";
        try (Connection ligacao = Conexao.abrir();
             PreparedStatement pedido = ligacao.prepareStatement(sql);
             ResultSet linhas = pedido.executeQuery()) {
            while (linhas.next()) {
                turmas.add(new Turma(linhas.getInt("id"), linhas.getString("nome"),
                        linhas.getString("turno"), linhas.getString("curso"), linhas.getString("classe")));
            }
        }
        return turmas;
    }

    public boolean existe(int id) throws SQLException {
        String sql = "SELECT 1 FROM turma WHERE id = ?";
        try (Connection ligacao = Conexao.abrir();
             PreparedStatement pedido = ligacao.prepareStatement(sql)) {
            pedido.setInt(1, id);
            try (ResultSet linhas = pedido.executeQuery()) {
                return linhas.next();
            }
        }
    }

    // Grava a turma e devolve-a com o id que a base de dados lhe deu
    public Turma criar(Turma t) throws SQLException {
        String sql = "INSERT INTO turma (nome, turno, curso, classe) VALUES (?, ?, ?, ?)";
        try (Connection ligacao = Conexao.abrir();
             PreparedStatement pedido = ligacao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pedido.setString(1, t.nome());
            pedido.setString(2, t.turno());
            pedido.setString(3, t.curso());
            pedido.setString(4, t.classe());
            pedido.executeUpdate();
            try (ResultSet chaves = pedido.getGeneratedKeys()) {
                chaves.next();
                return new Turma(chaves.getInt(1), t.nome(), t.turno(), t.curso(), t.classe());
            }
        }
    }

    public void editar(int id, Turma t) throws SQLException {
        String sql = "UPDATE turma SET nome = ?, turno = ?, curso = ?, classe = ? WHERE id = ?";
        try (Connection ligacao = Conexao.abrir();
             PreparedStatement pedido = ligacao.prepareStatement(sql)) {
            pedido.setString(1, t.nome());
            pedido.setString(2, t.turno());
            pedido.setString(3, t.curso());
            pedido.setString(4, t.classe());
            pedido.setInt(5, id);
            pedido.executeUpdate();
        }
    }
}
