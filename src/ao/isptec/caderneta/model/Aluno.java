package ao.isptec.caderneta.model;

// Um aluno. O JSON usa os nomes id, numeroProcesso, nome e turmaId.
public record Aluno(Integer id, String numeroProcesso, String nome, Integer turmaId) {
}
