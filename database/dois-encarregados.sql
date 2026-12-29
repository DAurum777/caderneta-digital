-- Corre uma vez numa base de dados que já existe. Não apaga dados.
-- Passa a permitir dois encarregados por aluno
SET NAMES utf8mb4;

ALTER TABLE aluno_encarregado DROP PRIMARY KEY, ADD PRIMARY KEY (aluno_id, encarregado_id);
