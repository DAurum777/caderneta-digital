package ao.isptec.caderneta.dao;

import ao.isptec.caderneta.model.Encarregado;
import ao.isptec.caderneta.util.Conexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Todas as consultas às tabelas encarregado e aluno_encarregado
public class EncarregadoDao {

    // Lista os encarregados por ordem de nome, cada um com os seus alunos
    public List<Encarregado> listar() throws SQLException {
        String sql = "SELECT e.id, e.nome, e.contacto, ae.aluno_id FROM encarregado e "
                + "LEFT JOIN aluno_encarregado ae ON ae.encarregado_id = e.id "
                + "ORDER BY e.nome, e.id";
        // Vem uma linha por aluno. O mapa junta as linhas do mesmo encarregado
        Map<Integer, Encarregado> mapa = new LinkedHashMap<>();
        try (Connection ligacao = Conexao.abrir();
             PreparedStatement pedido = ligacao.prepareStatement(sql);
             ResultSet linhas = pedido.executeQuery()) {
            while (linhas.next()) {
                int id = linhas.getInt("id");
                Encarregado e = mapa.get(id);
                if (e == null) {
                    e = new Encarregado(id, linhas.getString("nome"), linhas.getString("contacto"), new ArrayList<>());
                    mapa.put(id, e);
                }
                int alunoId = linhas.getInt("aluno_id");
                if (!linhas.wasNull()) {
                    e.alunoIds().add(alunoId);
                }
            }
        }
        return new ArrayList<>(mapa.values());
    }

    public boolean existe(int id) throws SQLException {
        String sql = "SELECT 1 FROM encarregado WHERE id = ?";
        try (Connection ligacao = Conexao.abrir();
             PreparedStatement pedido = ligacao.prepareStatement(sql)) {
            pedido.setInt(1, id);
            try (ResultSet linhas = pedido.executeQuery()) {
                return linhas.next();
            }
        }
    }

    // Quantos encarregados o aluno já tem, sem contar com o indicado
    public int contarOutros(int alunoId, Integer encarregadoId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM aluno_encarregado WHERE aluno_id = ? AND encarregado_id <> ?";
        try (Connection ligacao = Conexao.abrir();
             PreparedStatement pedido = ligacao.prepareStatement(sql)) {
            pedido.setInt(1, alunoId);
            // Um encarregado novo ainda não tem id. O 0 não existe na tabela
            pedido.setInt(2, encarregadoId == null ? 0 : encarregadoId);
            try (ResultSet linhas = pedido.executeQuery()) {
                linhas.next();
                return linhas.getInt(1);
            }
        }
    }

    // Retira o encarregado de um aluno. O encarregado e os contactos já feitos ficam guardados.
    // Devolve false se não havia essa ligação
    public boolean retirar(int encarregadoId, int alunoId) throws SQLException {
        String sql = "DELETE FROM aluno_encarregado WHERE encarregado_id = ? AND aluno_id = ?";
        try (Connection ligacao = Conexao.abrir();
             PreparedStatement pedido = ligacao.prepareStatement(sql)) {
            pedido.setInt(1, encarregadoId);
            pedido.setInt(2, alunoId);
            return pedido.executeUpdate() > 0;
        }
    }

    // Se o id vier a null, cria o encarregado. Depois associa os alunos.
    // Ou grava tudo, ou não grava nada. Devolve o id do encarregado
    public int guardar(Integer id, String nome, String contacto, List<Integer> alunoIds) throws SQLException {
        try (Connection ligacao = Conexao.abrir()) {
            ligacao.setAutoCommit(false);
            try {
                if (id == null) {
                    String sql = "INSERT INTO encarregado (nome, contacto) VALUES (?, ?)";
                    try (PreparedStatement pedido = ligacao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                        pedido.setString(1, nome);
                        pedido.setString(2, contacto);
                        pedido.executeUpdate();
                        try (ResultSet chaves = pedido.getGeneratedKeys()) {
                            chaves.next();
                            id = chaves.getInt(1);
                        }
                    }
                }
                // Se a ligação já existe, o ON DUPLICATE KEY deixa-a como está
                String sql = "INSERT INTO aluno_encarregado (aluno_id, encarregado_id) VALUES (?, ?) "
                        + "ON DUPLICATE KEY UPDATE encarregado_id = encarregado_id";
                try (PreparedStatement pedido = ligacao.prepareStatement(sql)) {
                    for (int alunoId : alunoIds) {
                        pedido.setInt(1, alunoId);
                        pedido.setInt(2, id);
                        pedido.executeUpdate();
                    }
                }
                ligacao.commit();
                return id;
            } catch (SQLException e) {
                ligacao.rollback();
                throw e;
            }
        }
    }
}
