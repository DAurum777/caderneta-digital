# Caderneta Digital do Coordenador de Turno

Projecto do Lab #02 de Engenharia de Software I, ISPTEC, 2026/2027.
Aplicação web para o coordenador de turno gerir turmas, alunos, ocorrências, medidas e o histórico de cada aluno.

- Turma: M1
- Grupo: GX
- Docente: Judson Paiva

## Membros

| Nome | Número | GitHub | Responsabilidade |
|---|---|---|---|
| Noélio Bastos | 20240413 | @ASTR0K1 | Product Owner e Developer |
| Dário Baptista | 20240234 | @DAurum777 | Scrum Master e Developer |
| Paulo Gaspar | 20240592 | @paulogaspar12 | Developer |

## Links

- Quadro Kanban: https://github.com/users/DAurum777/projects/1/views/1
- Processo do grupo: [processo.md](processo.md)
- Registo das sprints: [sprints](sprints/)
- Aplicação publicada: ainda não existe

## Documentação técnica

Requisitos: Java 17 ou superior (o JDK, com o `javac`) e MySQL 8. Para confirmar o Java, corre `java -version` e `javac -version`.

### Base de dados

1. Entra no MySQL como administrador e cria a base e o utilizador. Escolhe a palavra-passe que quiseres:

```sql
CREATE DATABASE caderneta CHARACTER SET utf8mb4;
CREATE USER 'caderneta'@'localhost' IDENTIFIED BY 'escolhe-uma-palavra-passe';
GRANT ALL PRIVILEGES ON caderneta.* TO 'caderneta'@'localhost';
```

2. Na pasta principal do projecto, entra com o utilizador novo:

```
mysql -u caderneta -p --default-character-set=utf8mb4 caderneta
```

3. Dentro do MySQL, cria as tabelas e carrega os dados de teste, por esta ordem:

```sql
SOURCE database/schema.sql;
SOURCE database/seed.sql;
```

4. Copia o `config.exemplo.properties` para `config.properties` e escreve a tua palavra-passe. O `config.properties` fica só no teu computador. O Git ignora este ficheiro.

### Compilar e executar

Corre estes comandos na pasta principal do projecto.

Windows (PowerShell):

```
mkdir out -Force
javac -encoding UTF-8 -cp "lib/*" -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp "out;lib/*" ao.isptec.caderneta.Main
```

Linux ou macOS:

```
mkdir -p out
javac -encoding UTF-8 -cp "lib/*" -d out $(find src -name "*.java")
java -cp "out:lib/*" ao.isptec.caderneta.Main
```

Depois abre `http://localhost:8080` no navegador. Deve aparecer a frase «A aplicação está a funcionar (servidor: ok).». Abre também `http://localhost:8080/api/saude`. Se a ligação à base de dados funcionar, aparece `"baseDeDados":"ok"`. Para parar o servidor, carrega em Ctrl+C.

Pastas:

- `src`: código Java do servidor e da API (endereços que começam por `/api`).
- `frontend`: HTML, CSS e JavaScript dos ecrãs. O servidor Java entrega estes ficheiros.
- `database`: criação das tabelas e dados de teste.
- `lib`: bibliotecas Java (driver do MySQL e Gson).

O servidor tem de arrancar na pasta principal do projecto, porque procura a pasta `frontend` e o `config.properties` a partir dela.

### Endereços da API

Todos os endereços devolvem JSON. Quando há um erro a resposta tem a forma `{"erro": "texto que explica como corrigir"}`.

- `GET /api/turmas`: lista as turmas.
- `POST /api/turmas`: cria uma turma. O corpo tem `nome`, `turno` (Manhã, Tarde ou Noite), `curso` e `classe`.
- `PUT /api/turmas/ID`: edita uma turma. O corpo é igual ao do POST.
- `GET /api/alunos?turma=ID`: lista os alunos de uma turma. Com `&nome=texto`, mostra só os alunos cujo nome contém o texto.
- `POST /api/alunos`: regista um aluno. O corpo tem `numeroProcesso`, `nome` e `turmaId`.

Limitação desta versão: estes endereços ainda não verificam o perfil de quem os usa. A verificação entra depois da entrada por palavra-passe que o Dario está a fazer

## Manual do utilizador

Por fazer.

## Relatório de testes

Por fazer.
