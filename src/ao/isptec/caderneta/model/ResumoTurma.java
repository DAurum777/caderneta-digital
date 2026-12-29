package ao.isptec.caderneta.model;

// Uma linha do resumo: a turma, quantas ocorrências teve e quantos alunos entraram nelas
public record ResumoTurma(Integer turmaId, String turma, String turno, String curso, String classe,
        int ocorrencias, int alunos) {
}
