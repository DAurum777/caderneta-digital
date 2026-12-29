package ao.isptec.caderneta.dao;

import ao.isptec.caderneta.model.Aluno;
import ao.isptec.caderneta.model.Contacto;
import ao.isptec.caderneta.model.Medida;
import ao.isptec.caderneta.model.Ocorrencia;
import ao.isptec.caderneta.model.OcorrenciaDoAluno;
import ao.isptec.caderneta.model.Pessoa;
import ao.isptec.caderneta.util.Conexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Todas as consultas às tabelas ocorrencia, ocorrencia_aluno e pessoa_ocorrencia
public class OcorrenciaDao {

    // Diz quantos dos ids existem na tabela aluno
    public int contarAlunos(List<Integer> ids) throws SQLException {
        // Só juntamos ao SQL as marcas ?, nunca valores. Os valores entram com setInt
        String marcas = String.join(", ", Collections.nCopies(ids.size(), "?"));
        String sql = "SELECT COUNT(*) FROM aluno WHERE id IN (" + marcas + ")";
        try (Connection ligacao = Conexao.abrir();
             PreparedStatement pedido = ligacao.prepareStatement(sql)) {
            for (int i = 0; i < ids.size(); i++) {
                pedido.setInt(i + 1, ids.get(i));
            }
            try (ResultSet linhas = pedido.executeQuery()) {
                linhas.next();
                return linhas.getInt(1);
            }
        }
    }

    // Lista as ocorrências de um aluno, da mais recente para a mais antiga
    public List<OcorrenciaDoAluno> listarPorAluno(int alunoId, List<Medida> medidas,
            List<Contacto> contactos) throws SQLException {
        String sql = "SELECT o.id, o.data, o.hora, o.descricao FROM ocorrencia o "
                + "JOIN ocorrencia_aluno oa ON oa.ocorrencia_id = o.id "
                + "WHERE oa.aluno_id = ? ORDER BY o.data DESC, o.hora DESC, o.id DESC";
        List<OcorrenciaDoAluno> ocorrencias = new ArrayList<>();
        try (Connection ligacao = Conexao.abrir();
             PreparedStatement pedido = ligacao.prepareStatement(sql)) {
            pedido.setInt(1, alunoId);
            try (ResultSet linhas = pedido.executeQuery()) {
                while (linhas.next()) {
                    LocalDate data = linhas.getObject("data", LocalDate.class);
                    LocalTime hora = linhas.getObject("hora", LocalTime.class);
                    int id = linhas.getInt("id");
                    // Ficam só as medidas desta ocorrência
                    List<Medida> desta = new ArrayList<>();
                    for (Medida medida : medidas) {
                        if (medida.ocorrenciaId() == id) {
                            desta.add(medida);
                        }
                    }
                    // E os contactos feitos por causa desta ocorrência
                    List<Contacto> feitos = new ArrayList<>();
                    for (Contacto contacto : contactos) {
                        if (contacto.ocorrenciaId() == id) {
                            feitos.add(contacto);
                        }
                    }
                    ocorrencias.add(new OcorrenciaDoAluno(id, data.toString(), hora.toString(),
                            linhas.getString("descricao"), desta, listarAlunos(ligacao, id),
                            listarPessoas(ligacao, id), feitos));
                }
            }
        }
        return ocorrencias;
    }

    // Os alunos que estiveram numa ocorrência, por ordem de nome
    private List<Aluno> listarAlunos(Connection ligacao, int ocorrenciaId) throws SQLException {
        String sql = "SELECT a.id, a.numero_processo, a.nome, a.turma_id FROM aluno a "
                + "JOIN ocorrencia_aluno oa ON oa.aluno_id = a.id "
                + "WHERE oa.ocorrencia_id = ? ORDER BY a.nome, a.id";
        List<Aluno> alunos = new ArrayList<>();
        try (PreparedStatement pedido = ligacao.prepareStatement(sql)) {
            pedido.setInt(1, ocorrenciaId);
            try (ResultSet linhas = pedido.executeQuery()) {
                while (linhas.next()) {
                    alunos.add(new Aluno(linhas.getInt("id"), linhas.getString("numero_processo"),
                            linhas.getString("nome"), linhas.getInt("turma_id")));
                }
            }
        }
        return alunos;
    }

    // As testemunhas e os intervenientes de uma ocorrência, pela ordem em que foram escritos
    private List<Pessoa> listarPessoas(Connection ligacao, int ocorrenciaId) throws SQLException {
        String sql = "SELECT nome, funcao, tipo FROM pessoa_ocorrencia WHERE ocorrencia_id = ? ORDER BY id";
        List<Pessoa> pessoas = new ArrayList<>();
        try (PreparedStatement pedido = ligacao.prepareStatement(sql)) {
            pedido.setInt(1, ocorrenciaId);
            try (ResultSet linhas = pedido.executeQuery()) {
                while (linhas.next()) {
                    pessoas.add(new Pessoa(linhas.getString("nome"), linhas.getString("funcao"),
                            linhas.getString("tipo")));
                }
            }
        }
        return pessoas;
    }

    // Grava a ocorrência, os alunos e as pessoas dela. Ou grava tudo, ou não grava nada
    public Ocorrencia criar(int coordenadorId, LocalDate data, LocalTime hora, String descricao, List<Integer> alunoIds,
            List<Pessoa> pessoas) throws SQLException {
        try (Connection ligacao = Conexao.abrir()) {
            ligacao.setAutoCommit(false); // começa uma transacção: nada fica gravado até ao commit
            try {
                int id;
                String sqlOcorrencia = "INSERT INTO ocorrencia (data, hora, descricao, coordenador_id) VALUES (?, ?, ?, ?)";
                try (PreparedStatement pedido = ligacao.prepareStatement(sqlOcorrencia, Statement.RETURN_GENERATED_KEYS)) {
                    pedido.setObject(1, data);
                    pedido.setObject(2, hora);
                    pedido.setString(3, descricao);
                    pedido.setInt(4, coordenadorId);
                    pedido.executeUpdate();
                    try (ResultSet chaves = pedido.getGeneratedKeys()) {
                        chaves.next();
                        id = chaves.getInt(1);
                    }
                }

                String sqlAlunos = "INSERT INTO ocorrencia_aluno (ocorrencia_id, aluno_id) VALUES (?, ?)";
                try (PreparedStatement pedido = ligacao.prepareStatement(sqlAlunos)) {
                    for (int alunoId : alunoIds) {
                        pedido.setInt(1, id);
                        pedido.setInt(2, alunoId);
                        pedido.addBatch(); // junta este aluno ao lote
                    }
                    pedido.executeBatch(); // envia o lote todo
                }

                String sqlPessoas = "INSERT INTO pessoa_ocorrencia (ocorrencia_id, nome, funcao, tipo) VALUES (?, ?, ?, ?)";
                try (PreparedStatement pedido = ligacao.prepareStatement(sqlPessoas)) {
                    for (Pessoa pessoa : pessoas) {
                        pedido.setInt(1, id);
                        pedido.setString(2, pessoa.nome());
                        pedido.setString(3, pessoa.funcao());
                        pedido.setString(4, pessoa.tipo());
                        pedido.executeUpdate();
                    }
                }

                ligacao.commit(); // só aqui fica tudo gravado
                return new Ocorrencia(id, data.toString(), hora.toString(), descricao, alunoIds, pessoas);
            } catch (SQLException e) {
                ligacao.rollback(); // desfaz o que já foi feito nesta transacção
                throw e;
            }
        }
    }
}