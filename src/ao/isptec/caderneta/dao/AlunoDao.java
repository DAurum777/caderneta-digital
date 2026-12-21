package ao.isptec.caderneta.dao;

import ao.isptec.caderneta.model.Aluno;
import ao.isptec.caderneta.util.Conexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

// Todas as consultas à tabela aluno
public class AlunoDao {

    // Lista os alunos de uma turma. Se vier um nome, mostra só os alunos cujo nome o contém
    public List<Aluno> listar(int turmaId, String nome) throws SQLException {
        boolean filtrar = nome != null && !nome.isBlank();
        String sql = "SELECT id, numero_processo, nome, turma_id FROM aluno WHERE turma_id = ?";
        if (filtrar) {
            sql += " AND nome LIKE ?";
        }
        sql += " ORDER BY nome";

        List<Aluno> alunos = new ArrayList<>();
        try (Connection ligacao = Conexao.abrir();
             PreparedStatement pedido = ligacao.prepareStatement(sql)) {
            pedido.setInt(1, turmaId);
            if (filtrar) {
                pedido.setString(2, "%" + nome.trim() + "%");
            }
            try (ResultSet linhas = pedido.executeQuery()) {
                while (linhas.next()) {
                    alunos.add(new Aluno(linhas.getInt("id"), linhas.getString("numero_processo"),
                            linhas.getString("nome"), linhas.getInt("turma_id")));
                }
            }
        }
        return alunos;
    }

    // Procura um aluno pelo id. Devolve o aluno, ou null se não existir
    public Aluno buscar(int id) throws SQLException {
        String sql = "SELECT id, numero_processo, nome, turma_id FROM aluno WHERE id = ?";
        try (Connection ligacao = Conexao.abrir();
             PreparedStatement pedido = ligacao.prepareStatement(sql)) {
            pedido.setInt(1, id);
            try (ResultSet linhas = pedido.executeQuery()) {
                if (linhas.next()) {
                    return new Aluno(linhas.getInt("id"), linhas.getString("numero_processo"),
                            linhas.getString("nome"), linhas.getInt("turma_id"));
                }
                return null;
            }
        }
    }

    public boolean existeNumeroProcesso(String numeroProcesso) throws SQLException {
        String sql = "SELECT 1 FROM aluno WHERE numero_processo = ?";
        try (Connection ligacao = Conexao.abrir();
             PreparedStatement pedido = ligacao.prepareStatement(sql)) {
            pedido.setString(1, numeroProcesso);
            try (ResultSet linhas = pedido.executeQuery()) {
                return linhas.next();
            }
        }
    }

    // Grava o aluno e devolve-o com o id que a base de dados lhe deu
    public Aluno criar(Aluno a) throws SQLException {
        String sql = "INSERT INTO aluno (numero_processo, nome, turma_id) VALUES (?, ?, ?)";
        try (Connection ligacao = Conexao.abrir();
             PreparedStatement pedido = ligacao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pedido.setString(1, a.numeroProcesso());
            pedido.setString(2, a.nome());
            pedido.setInt(3, a.turmaId());
            pedido.executeUpdate();
            try (ResultSet chaves = pedido.getGeneratedKeys()) {
                chaves.next();
                return new Aluno(chaves.getInt(1), a.numeroProcesso(), a.nome(), a.turmaId());
            }
        }
    }
}