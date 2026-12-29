package ao.isptec.caderneta.model;

import java.util.List;

// Uma ocorrência vista no histórico de um aluno, com as medidas desse aluno.
// Leva os alunos que estiveram na ocorrência, para aplicar a mesma medida a vários.
// A data vem como texto ano-mês-dia (2026-12-15) e a hora como horas:minutos (10:30).
public record OcorrenciaDoAluno(Integer id, String data, String hora, String descricao, List<Medida> medidas, List<Aluno> alunos,
        List<Pessoa> pessoas, List<Contacto> contactos) {
}