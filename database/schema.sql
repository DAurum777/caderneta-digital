-- Tabelas das Sprint 4 e 5
SET NAMES utf8mb4;

-- As tabelas que apontam para outras apagam-se primeiro
DROP TABLE IF EXISTS contacto;
DROP TABLE IF EXISTS aluno_encarregado;
DROP TABLE IF EXISTS encarregado;
DROP TABLE IF EXISTS medida;
DROP TABLE IF EXISTS pessoa_ocorrencia;
DROP TABLE IF EXISTS ocorrencia_aluno;
DROP TABLE IF EXISTS ocorrencia;
DROP TABLE IF EXISTS aluno;
DROP TABLE IF EXISTS turma;
DROP TABLE IF EXISTS sessao;
DROP TABLE IF EXISTS tentativa;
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


-- Encarregados de educação
CREATE TABLE encarregado (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    contacto VARCHAR(20) NOT NULL
) DEFAULT CHARSET=utf8mb4;

-- Os encarregados de cada aluno (até dois, o servidor confirma).
-- A chave junta os dois campos, por isso o mesmo par não se repete
CREATE TABLE aluno_encarregado (
    aluno_id INT NOT NULL,
    encarregado_id INT NOT NULL,
    PRIMARY KEY (aluno_id, encarregado_id),
    FOREIGN KEY (aluno_id) REFERENCES aluno(id),
    FOREIGN KEY (encarregado_id) REFERENCES encarregado(id)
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

-- Uma medida responde a um aluno numa ocorrência. A chave estrangeira junta os dois campos,
-- por isso o MySQL só aceita um aluno que esteve nessa ocorrência
CREATE TABLE medida (
    id INT AUTO_INCREMENT PRIMARY KEY,
    ocorrencia_id INT NOT NULL,
    aluno_id INT NOT NULL,
    descricao TEXT NOT NULL,
    estado ENUM('Pendente', 'Cumprida') NOT NULL DEFAULT 'Pendente',
    data DATE NOT NULL,
    FOREIGN KEY (ocorrencia_id, aluno_id) REFERENCES ocorrencia_aluno(ocorrencia_id, aluno_id)
) DEFAULT CHARSET=utf8mb4;

-- Quem entrou. O código vai no cookie. A comparação distingue maiúsculas de minúsculas
CREATE TABLE sessao (
    codigo CHAR(43) CHARACTER SET ascii COLLATE ascii_bin PRIMARY KEY,
    utilizador_id INT NOT NULL,
    ultimo_uso DATETIME NOT NULL,
    FOREIGN KEY (utilizador_id) REFERENCES utilizador(id)
) DEFAULT CHARSET=utf8mb4;

-- Entradas falhadas por nome de utilizador
CREATE TABLE tentativa (
    nome_utilizador VARCHAR(50) PRIMARY KEY,
    falhas INT NOT NULL DEFAULT 0,
    bloqueado_ate DATETIME NULL
) DEFAULT CHARSET=utf8mb4;
