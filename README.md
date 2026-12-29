# Caderneta Digital do Coordenador de Turno

Projecto do Lab #02 de Engenharia de Software I, ISPTEC, 2026/2027.
Aplicação web para o coordenador de turno gerir turmas, alunos, ocorrências, medidas e o histórico de cada aluno.

- Turma: M1
- Grupo: G5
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

Depois abre `http://localhost:8080` no navegador. Aparece o ecrã de entrar. Entra com uma das contas da secção Contas de teste, mais abaixo. Abre também `http://localhost:8080/api/saude`. Se a ligação à base de dados funcionar, aparece `"baseDeDados":"ok"`. Para parar o servidor, carrega em Ctrl+C.

Pastas:

- `src`: código Java do servidor e da API (endereços que começam por `/api`).
- `frontend`: HTML, CSS e JavaScript dos ecrãs. O servidor Java entrega estes ficheiros.
- `database`: criação das tabelas e dados de teste.
- `lib`: bibliotecas Java (driver do MySQL e Gson).

O servidor tem de arrancar na pasta principal do projecto, porque procura a pasta `frontend` e o `config.properties` a partir dela.

### Endereços da API

Todos os endereços devolvem JSON. Quando há um erro, a resposta tem a forma `{"erro": "texto que explica como corrigir"}`.

Entrar na aplicação:

- `POST /api/entrar`: entra na aplicação. O corpo tem `nomeUtilizador` e `palavraPasse`. A resposta tem `nome` e `perfil`. O servidor guarda a sessão num cookie.
- `GET /api/eu`: diz quem entrou. A resposta tem `nome` e `perfil`.
- `POST /api/sair`: termina a sessão.

Turmas e alunos:

- `GET /api/turmas`: lista as turmas.
- `POST /api/turmas`: cria uma turma. O corpo tem `nome`, `turno` (Manhã, Tarde ou Noite), `curso` e `classe`.
- `PUT /api/turmas/ID`: edita uma turma. O corpo é igual ao do POST.
- `GET /api/alunos?turma=ID`: lista os alunos de uma turma. Com `&nome=texto`, mostra só os alunos cujo nome contém o texto.
- `POST /api/alunos`: regista um aluno. O corpo tem `numeroProcesso`, `nome` e `turmaId`.

Ocorrências:

- `POST /api/ocorrencias`: regista uma ocorrência com um ou mais alunos. O corpo tem `data` (por exemplo 2026-12-15), `hora` (por exemplo 10:30), `descricao` e `alunoIds` (a lista com os números dos alunos). O servidor guarda também o coordenador que a registou, tirado da sessão.
- `GET /api/historico?aluno=ID`: mostra o histórico de um aluno. A resposta tem o `aluno` e as `ocorrencias` em que ele entrou, da mais recente para a mais antiga. Cada ocorrência tem `id`, `data`, `hora`, `descricao`, `medidas` e `alunos` (todos os que estiveram nela). Cada medida tem `id`, `ocorrenciaId`, `alunoId`, `descricao`, `estado` e `data`. Se o aluno não tiver ocorrências, a lista vem vazia. Responde 400 se faltar o número do aluno e 404 se o aluno não existir.

Medidas:

- `POST /api/medidas`: regista uma medida para um aluno de uma ocorrência. O corpo tem `ocorrenciaId`, `alunoId` e `descricao`. A medida começa com o estado Pendente e o servidor guarda o dia de hoje. O aluno tem de ter estado nessa ocorrência.
- `PUT /api/medidas/ID`: muda o estado de uma medida. O corpo tem `estado`, que é Pendente ou Cumprida.

Quem tem acesso a cada endereço:

- Sem entrar, os endereços de turmas, alunos, ocorrências, medidas e histórico respondem 401.
- Com um perfil sem acesso, respondem 403.
- Ver turmas e alunos: o Administrador, o Coordenador de turno e a Direcção.
- Criar e editar turmas: só o Administrador.
- Registar alunos: só o Coordenador de turno.
- Registar ocorrências: só o Coordenador de turno.
- Ver o histórico de um aluno: o Administrador, o Coordenador de turno e a Direcção.
- Registar medidas e mudar o estado delas: só o Coordenador de turno.

### Contas de teste

O `seed.sql` cria três contas fictícias, cada uma com um perfil. Os utilizadores vêm só do `seed.sql`, porque a aplicação ainda não cria utilizadores.

- `administrador`, palavra-passe `PALAVRA1`, perfil Administrador.
- `coordenador`, palavra-passe `PALAVRA2`, perfil Coordenador de turno.
- `direccao`, palavra-passe `PALAVRA3`, perfil Direcção.

### Como funciona a entrada

A base de dados não guarda a palavra-passe em texto. Guarda só um resumo dela (hash PBKDF2 com sal aleatório). Quando alguém entra, o servidor cria um código aleatório e guarda-o na base de dados. O navegador recebe esse código num cookie chamado `sessao`. O JavaScript das páginas não lê o cookie (HttpOnly) e o navegador só o envia em pedidos do mesmo sítio (SameSite=Strict). Quando a pessoa sai, o servidor apaga a sessão.

Se os dados estão errados, a mensagem não diz se o erro está no utilizador ou na palavra-passe.

Há duas regras para proteger as contas:

- Depois de 5 entradas falhadas com o mesmo nome de utilizador, o servidor responde 429 durante 5 minutos, mesmo com a palavra-passe certa.
- A sessão expira depois de 30 minutos sem uso. Depois disso, a pessoa entra outra vez.

Quem já tinha a base de dados criada corre outra vez o `schema.sql` e o `seed.sql`. Este passo apaga os dados de teste.

### Limitações da entrada

- Quem souber um nome de utilizador consegue bloquear essa conta durante 5 minutos, ao falhar de propósito.
- O servidor responde mais depressa quando o utilizador não existe. Em teoria, quem mede o tempo de resposta consegue saber se um nome de utilizador existe.
- Todos os coordenadores de turno vêem todas as turmas. Ainda não ligamos cada coordenador às suas turmas.
## Manual do utilizador

Por fazer.

## Relatório de testes

Por fazer.
