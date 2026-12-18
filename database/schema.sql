-- Tabelas da Sprint 4
SET NAMES utf8mb4;

-- As tabelas que apontam para outras apagam-se primeiro
DROP TABLE IF EXISTS ocorrencia_aluno;
DROP TABLE IF EXISTS ocorrencia;
DROP TABLE IF EXISTS aluno;
DROP TABLE IF EXISTS turma;
DROP TABLE IF EXISTS utilizador;

CREATE TABLE utilizador (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome_utilizador VARCHAR(50) NOT NULL UNIQUE,
    nome VARCHAR(100) NOT NULL,
    palavra_passe_hash VARCHAR(100) NOT NULL,
    perfil ENUM('Administrador', 'Coordenador de turno', 'Direcção') NOT NULL
) DEFAULT CHARSET=utf8mb4;

CREATE TABLE turma (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(50) NOT NULL,
    turno ENUM('Manhã', 'Tarde', 'Noite') NOT NULL,
    curso VARCHAR(100) NOT NULL,
    classe VARCHAR(20) NOT NULL
) DEFAULT CHARSET=utf8mb4;

CREATE TABLE aluno (
    id INT AUTO_INCREMENT PRIMARY KEY,
    numero_processo VARCHAR(20) NOT NULL UNIQUE,
    nome VARCHAR(100) NOT NULL,
    turma_id INT NOT NULL,
    FOREIGN KEY (turma_id) REFERENCES turma(id)
) DEFAULT CHARSET=utf8mb4;

CREATE TABLE ocorrencia (
    id INT AUTO_INCREMENT PRIMARY KEY,
    data DATE NOT NULL,
    hora TIME NOT NULL,
    descricao TEXT NOT NULL,
    coordenador_id INT NOT NULL,
    FOREIGN KEY (coordenador_id) REFERENCES utilizador(id)
) DEFAULT CHARSET=utf8mb4;

-- A chave primária junta os dois campos, por isso o mesmo aluno não entra duas vezes na mesma ocorrência
CREATE TABLE ocorrencia_aluno (
    ocorrencia_id INT NOT NULL,
    aluno_id INT NOT NULL,
    PRIMARY KEY (ocorrencia_id, aluno_id),
    FOREIGN KEY (ocorrencia_id) REFERENCES ocorrencia(id),
    FOREIGN KEY (aluno_id) REFERENCES aluno(id)
) DEFAULT CHARSET=utf8mb4;
