package ao.isptec.caderneta.model;

import java.util.List;

// Um encarregado de educação e os números (id) dos alunos que tem a seu cargo
public record Encarregado(Integer id, String nome, String contacto, List<Integer> alunoIds) {
}
