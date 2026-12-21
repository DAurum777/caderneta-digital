package ao.isptec.caderneta.model;

import java.util.List;

// O histórico de um aluno: os dados do aluno e as ocorrências em que ele entrou.
// A lista vem da mais recente para a mais antiga.
public record Historico(Aluno aluno, List<OcorrenciaDoAluno> ocorrencias) {
}