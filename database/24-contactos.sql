-- Corre uma vez numa base de dados que já existe. Não apaga dados
SET NAMES utf8mb4;

-- Contactos com os encarregados. Cada contacto é sobre um aluno numa ocorrência,
-- por isso a ocorrência sabe se o encarregado já foi contactado
CREATE TABLE contacto (
    id INT AUTO_INCREMENT PRIMARY KEY,
    ocorrencia_id INT NOT NULL,
    aluno_id INT NOT NULL,
    encarregado_id INT NOT NULL,
    data DATE NOT NULL,
    modo ENUM('Telefone', 'Mensagem', 'Reunião') NOT NULL,
    resumo TEXT NOT NULL,
    FOREIGN KEY (ocorrencia_id, aluno_id) REFERENCES ocorrencia_aluno(ocorrencia_id, aluno_id),
    FOREIGN KEY (encarregado_id) REFERENCES encarregado(id)
) DEFAULT CHARSET=utf8mb4;
