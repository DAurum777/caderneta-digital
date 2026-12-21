package ao.isptec.caderneta.model;

// Uma medida aplicada a um aluno numa ocorrência.
// No POST, o cliente envia só ocorrenciaId, alunoId e descricao. No PUT, envia só estado.
// O id, o estado inicial (Pendente) e a data (hoje) são do servidor.
// A data vai como texto ano-mês-dia, como no resto da API.
public record Medida(Integer id, Integer ocorrenciaId, Integer alunoId, String descricao, String estado, String data) {
}