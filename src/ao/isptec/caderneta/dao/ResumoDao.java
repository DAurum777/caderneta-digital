package ao.isptec.caderneta.dao;

import ao.isptec.caderneta.model.ResumoTurma;
import ao.isptec.caderneta.util.Conexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// Conta as ocorrências de cada turma num período
public class ResumoDao {

    public List<ResumoTurma> porTurma(LocalDate de, LocalDate ate) throws SQLException {
        // LEFT JOIN mantém as turmas sem ocorrências, com zero.
        // DISTINCT conta uma vez a ocorrência que tem vários alunos da mesma turma
        String sql = "SELECT t.id, t.nome, t.turno, t.curso, t.classe, "
                + "COUNT(DISTINCT o.id) AS ocorrencias, "
                + "COUNT(DISTINCT CASE WHEN o.id IS NOT NULL THEN a.id END) AS alunos "
                + "FROM turma t "
                + "LEFT JOIN aluno a ON a.turma_id = t.id "
                + "LEFT JOIN ocorrencia_aluno oa ON oa.aluno_id = a.id "
                + "LEFT JOIN ocorrencia o ON o.id = oa.ocorrencia_id AND o.data BETWEEN ? AND ? "
                + "GROUP BY t.id, t.nome, t.turno, t.curso, t.classe "
                + "ORDER BY ocorrencias DESC, t.nome";
        List<ResumoTurma> linhasDoResumo = new ArrayList<>();
        try (Connection ligacao = Conexao.abrir();
             PreparedStatement pedido = ligacao.prepareStatement(sql)) {
            pedido.setObject(1, de);
            pedido.setObject(2, ate);
            try (ResultSet linhas = pedido.executeQuery()) {
                while (linhas.next()) {
                    linhasDoResumo.add(new ResumoTurma(linhas.getInt("id"), linhas.getString("nome"),
                            linhas.getString("turno"), linhas.getString("curso"), linhas.getString("classe"),
                            linhas.getInt("ocorrencias"), linhas.getInt("alunos")));
                }
            }
        }
        return linhasDoResumo;
    }
}
