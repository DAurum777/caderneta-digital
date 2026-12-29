package ao.isptec.caderneta.model;

import java.util.List;

// Uma ocorrência com vários alunos.
// A data vem como texto ano-mês-dia (2026-12-15) e a hora como horas:minutos (10:30).
// O coordenador não vem no JSON. O servidor descobre-o pela sessão de quem entrou.
public record Ocorrencia(Integer id, String data, String hora, String descricao, List<Integer> alunoIds,
        List<Pessoa> pessoas) {
}
