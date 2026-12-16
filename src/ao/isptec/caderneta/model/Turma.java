package ao.isptec.caderneta.model;

// Uma turma. Um "record" é uma classe curta que só guarda dados.
// O Gson usa os nomes dos campos (id, nome, turno, curso, classe) como nomes do JSON.
public record Turma(Integer id, String nome, String turno, String curso, String classe) {
}
