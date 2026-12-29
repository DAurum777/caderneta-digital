package ao.isptec.caderneta.dao;

import ao.isptec.caderneta.model.Contacto;
import ao.isptec.caderneta.util.Conexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// Todas as consultas à tabela contacto
public class ContactoDao {

    // Os contactos sobre um aluno, pela ordem das datas
    public List<Contacto> listarPorAluno(int alunoId) throws SQLException {
        String sql = "SELECT c.id, c.ocorrencia_id, c.aluno_id, c.data, c.modo, c.resumo, e.nome FROM contacto c "
                + "JOIN encarregado e ON e.id = c.encarregado_id "
                + "WHERE c.aluno_id = ? ORDER BY c.data, c.id";
        List<Contacto> contactos = new ArrayList<>();
        try (Connection ligacao = Conexao.abrir();
             PreparedStatement pedido = ligacao.prepareStatement(sql)) {
            pedido.setInt(1, alunoId);
            try (ResultSet linhas = pedido.executeQuery()) {
                while (linhas.next()) {
                    contactos.add(new Contacto(linhas.getInt("id"), linhas.getInt("ocorrencia_id"),
                            linhas.getInt("aluno_id"), linhas.getObject("data", LocalDate.class).toString(),
                            linhas.getString("modo"), linhas.getString("resumo"), linhas.getString("nome"), null));
                }
            }
        }
        return contactos;
    }

    // O dia da ocorrência, ou null se o aluno não esteve nela
    public LocalDate dataDaOcorrencia(int ocorrenciaId, int alunoId) throws SQLException {
        String sql = "SELECT o.data FROM ocorrencia o JOIN ocorrencia_aluno oa ON oa.ocorrencia_id = o.id "
                + "WHERE o.id = ? AND oa.aluno_id = ?";
        try (Connection ligacao = Conexao.abrir();
             PreparedStatement pedido = ligacao.prepareStatement(sql)) {
            pedido.setInt(1, ocorrenciaId);
            pedido.setInt(2, alunoId);
            try (ResultSet linhas = pedido.executeQuery()) {
                return linhas.next() ? linhas.getObject("data", LocalDate.class) : null;
            }
        }
    }

    // Diz se esta pessoa é encarregado deste aluno
    public boolean eEncarregado(int alunoId, int encarregadoId) throws SQLException {
        String sql = "SELECT 1 FROM aluno_encarregado WHERE aluno_id = ? AND encarregado_id = ?";
        try (Connection ligacao = Conexao.abrir();
             PreparedStatement pedido = ligacao.prepareStatement(sql)) {
            pedido.setInt(1, alunoId);
            pedido.setInt(2, encarregadoId);
            try (ResultSet linhas = pedido.executeQuery()) {
                return linhas.next();
            }
        }
    }

    // Grava o contacto e devolve o id que a base de dados lhe deu
    public int criar(int ocorrenciaId, int alunoId, int encarregadoId, LocalDate data, String modo, String resumo)
            throws SQLException {
        String sql = "INSERT INTO contacto (ocorrencia_id, aluno_id, encarregado_id, data, modo, resumo) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection ligacao = Conexao.abrir();
             PreparedStatement pedido = ligacao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pedido.setInt(1, ocorrenciaId);
            pedido.setInt(2, alunoId);
            pedido.setInt(3, encarregadoId);
            pedido.setObject(4, data);
            pedido.setString(5, modo);
            pedido.setString(6, resumo);
            pedido.executeUpdate();
            try (ResultSet chaves = pedido.getGeneratedKeys()) {
                chaves.next();
                return chaves.getInt(1);
            }
        }
    }
}
