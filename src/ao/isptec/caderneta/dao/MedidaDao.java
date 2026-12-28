package ao.isptec.caderneta.dao;

import ao.isptec.caderneta.model.Medida;
import ao.isptec.caderneta.util.Conexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// Todas as consultas à tabela medida
public class MedidaDao {

    // Diz se este aluno esteve nesta ocorrência. Só então existe uma medida para ele
    public boolean alunoEstaNaOcorrencia(int ocorrenciaId, int alunoId) throws SQLException {
        String sql = "SELECT 1 FROM ocorrencia_aluno WHERE ocorrencia_id = ? AND aluno_id = ?";
        try (Connection ligacao = Conexao.abrir();
             PreparedStatement pedido = ligacao.prepareStatement(sql)) {
            pedido.setInt(1, ocorrenciaId);
            pedido.setInt(2, alunoId);
            try (ResultSet linhas = pedido.executeQuery()) {
                return linhas.next();
            }
        }
    }

    // Grava a medida e devolve-a com o id que a base de dados lhe deu. O estado começa Pendente
    public Medida criar(int ocorrenciaId, int alunoId, String descricao, LocalDate data) throws SQLException {
        String sql = "INSERT INTO medida (ocorrencia_id, aluno_id, descricao, data) VALUES (?, ?, ?, ?)";
        try (Connection ligacao = Conexao.abrir();
             PreparedStatement pedido = ligacao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pedido.setInt(1, ocorrenciaId);
            pedido.setInt(2, alunoId);
            pedido.setString(3, descricao);
            pedido.setObject(4, data);
            pedido.executeUpdate();
            try (ResultSet chaves = pedido.getGeneratedKeys()) {
                chaves.next();
                return new Medida(chaves.getInt(1), ocorrenciaId, alunoId, descricao, "Pendente", data.toString());
            }
        }
    }

    // Procura uma medida pelo id. Devolve null se não existir
    public Medida buscar(int id) throws SQLException {
        String sql = "SELECT id, ocorrencia_id, aluno_id, descricao, estado, data FROM medida WHERE id = ?";
        try (Connection ligacao = Conexao.abrir();
             PreparedStatement pedido = ligacao.prepareStatement(sql)) {
            pedido.setInt(1, id);
            try (ResultSet linhas = pedido.executeQuery()) {
                if (!linhas.next()) {
                    return null;
                }
                return new Medida(linhas.getInt("id"), linhas.getInt("ocorrencia_id"), linhas.getInt("aluno_id"),
                        linhas.getString("descricao"), linhas.getString("estado"),
                        linhas.getObject("data", LocalDate.class).toString());
            }
        }
    }

    // Todas as medidas de um aluno, da mais antiga para a mais recente
    public List<Medida> listarPorAluno(int alunoId) throws SQLException {
        String sql = "SELECT id, ocorrencia_id, aluno_id, descricao, estado, data FROM medida "
                + "WHERE aluno_id = ? ORDER BY data, id";
        List<Medida> medidas = new ArrayList<>();
        try (Connection ligacao = Conexao.abrir();
             PreparedStatement pedido = ligacao.prepareStatement(sql)) {
            pedido.setInt(1, alunoId);
            try (ResultSet linhas = pedido.executeQuery()) {
                while (linhas.next()) {
                    medidas.add(new Medida(linhas.getInt("id"), linhas.getInt("ocorrencia_id"), linhas.getInt("aluno_id"),
                            linhas.getString("descricao"), linhas.getString("estado"),
                            linhas.getObject("data", LocalDate.class).toString()));
                }
            }
        }
        return medidas;
    }

    // Troca o estado da medida. O controlador já confirmou que a medida existe
    public void mudarEstado(int id, String estado) throws SQLException {
        String sql = "UPDATE medida SET estado = ? WHERE id = ?";
        try (Connection ligacao = Conexao.abrir();
             PreparedStatement pedido = ligacao.prepareStatement(sql)) {
            pedido.setString(1, estado);
            pedido.setInt(2, id);
            pedido.executeUpdate();
        }
    }
}