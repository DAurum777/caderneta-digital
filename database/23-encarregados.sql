-- Corre uma vez numa base de dados que já existe. Não apaga dados
SET NAMES utf8mb4;

-- Encarregados de educação
CREATE TABLE encarregado (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    contacto VARCHAR(20) NOT NULL
) DEFAULT CHARSET=utf8mb4;

-- Que encarregado tem cada aluno. O aluno é a chave primária, por isso só tem um.
-- O mesmo encarregado pode aparecer em várias linhas, uma por aluno
CREATE TABLE aluno_encarregado (
    aluno_id INT PRIMARY KEY,
    encarregado_id INT NOT NULL,
    FOREIGN KEY (aluno_id) REFERENCES aluno(id),
    FOREIGN KEY (encarregado_id) REFERENCES encarregado(id)
) DEFAULT CHARSET=utf8mb4;
