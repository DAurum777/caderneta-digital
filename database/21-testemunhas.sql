-- Corre uma vez numa base de dados que já existe. Não apaga dados
SET NAMES utf8mb4;

-- Testemunhas e intervenientes de uma ocorrência. O nome é escrito à mão,
-- porque a pessoa pode ser um professor ou um funcionário
CREATE TABLE pessoa_ocorrencia (
    id INT AUTO_INCREMENT PRIMARY KEY,
    ocorrencia_id INT NOT NULL,
    nome VARCHAR(100) NOT NULL,
    funcao ENUM('Aluno', 'Professor', 'Funcionário') NOT NULL,
    tipo ENUM('Testemunha', 'Interveniente') NOT NULL,
    FOREIGN KEY (ocorrencia_id) REFERENCES ocorrencia(id)
) DEFAULT CHARSET=utf8mb4;
