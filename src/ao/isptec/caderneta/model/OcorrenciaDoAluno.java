package ao.isptec.caderneta.model;


// Uma ocorrência vista no histórico de um aluno.
// Não leva a lista de alunos, porque o histórico já é de um só aluno.
// A data vem como texto ano-mês-dia (2026-12-15) e a hora como horas:minutos (10:30).
public record OcorrenciaDoAluno(Integer id, String data, String hora, String descricao) {
}