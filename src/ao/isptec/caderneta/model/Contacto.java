package ao.isptec.caderneta.model;

// Um contacto com um encarregado. A data vem como texto ano-mês-dia (2026-12-15).
// O modo é Telefone, Mensagem ou Reunião.
// O pedido leva o encarregadoId (quem foi contactado). O nome é o servidor que preenche
public record Contacto(Integer id, Integer ocorrenciaId, Integer alunoId, String data, String modo, String resumo,
        String encarregado, Integer encarregadoId) {
}
