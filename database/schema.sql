-- Tabelas da Sprint 4
SET NAMES utf8mb4;

-- O aluno apaga-se primeiro porque aponta para a turma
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