package ao.isptec.caderneta.model;

// Uma testemunha ou um interveniente numa ocorrência.
// A função é Aluno, Professor ou Funcionário. O tipo é Testemunha ou Interveniente.
public record Pessoa(String nome, String funcao, String tipo) {
}
