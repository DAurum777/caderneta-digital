-- Dados de teste da Sprint 4, todos ficticios
-- Corre sempre depois do schema.sql
SET NAMES utf8mb4;

-- Tres utilizadores, um por perfil
INSERT INTO utilizador (nome_utilizador, nome, palavra_passe_hash, perfil) VALUES
('administrador', 'Administrador de Teste', 'lP3c64c9I6jIxBVkQXoWCg==:I/TQOQYLaRulplqR2TnSRwyZxDnbM2R1Ge+YXw6KPOw=', 'Administrador'),
('coordenador', 'Coordenador de Teste', 'IkARTy2hDmh/ciBBaRIZZw==:pBES8RKCy/559K9V2OFY8Ezr5VjfykHMP9i6knfjsEw=', 'Coordenador de turno'),
('direccao', 'Direcção de Teste', '5hGwEF/kxESP4uMS3SFoGA==:DMbib1xXWbgTEMT1uNGPHBj7pPa+V60lUQDTovxcBIo=', 'Direcção');

-- Tres turmas
INSERT INTO turma (nome, turno, curso, classe) VALUES
('10A', 'Manhã', 'Informática', '10.ª'),
('11B', 'Tarde', 'Contabilidade', '11.ª'),
('12C', 'Noite', 'Informática', '12.ª');

-- Dez alunos, ligados a turma pelo numero 1, 2 ou 3
INSERT INTO aluno (numero_processo, nome, turma_id) VALUES
('2026001', 'Beatriz Fernandes', 1),
('2026002', 'Carlos Domingos', 1),
('2026003', 'Diana Pereira', 1),
('2026004', 'Eduardo Santos', 1),
('2026005', 'Fátima Gomes', 2),
('2026006', 'Gabriel Neto', 2),
('2026007', 'Helena Costa', 2),
('2026008', 'Ivo Mendes', 3),
('2026009', 'Joana Baptista', 3),
('2026010', 'Luís Cardoso', 3);