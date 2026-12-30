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
- Aplicação publicada: https://caderneta-digital-bfyy.onrender.com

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

- `POST /api/ocorrencias`: regista uma ocorrência com um ou mais alunos. O corpo tem `data` (por exemplo 2026-12-15), `hora` (por exemplo 10:30), `descricao` e `alunoIds` (a lista com os números dos alunos). A lista `pessoas` é opcional e guarda as testemunhas e os intervenientes, cada um com `nome`, `funcao` (Aluno, Professor ou Funcionário) e `tipo` (Testemunha ou Interveniente). O servidor guarda também o coordenador que a registou, tirado da sessão.
- `GET /api/encarregados`: lista os encarregados, cada um com `id`, `nome`, `contacto` e `alunoIds`. Os três perfis consultam.
- `POST /api/encarregados`: regista um encarregado e associa alunos. O corpo tem `nome`, `contacto` e `alunoIds`. Para um encarregado que já existe, envia `id` e `alunoIds`. Cada aluno tem no máximo dois. Só o Coordenador de turno.
- `DELETE /api/encarregados?encarregado=ID&aluno=ID`: retira o encarregado desse aluno. Só o Coordenador de turno.
- `POST /api/contactos`: regista um contacto com o encarregado de um aluno numa ocorrência. O corpo tem `ocorrenciaId`, `alunoId`, `encarregadoId`, `data`, `modo` (Telefone, Mensagem ou Reunião) e `resumo`. Só o Coordenador de turno.
- `GET /api/historico?aluno=ID`: mostra o histórico de um aluno. A resposta tem o `aluno` e as `ocorrencias` em que ele entrou, da mais recente para a mais antiga. Cada ocorrência tem `id`, `data`, `hora`, `descricao`, `medidas`, `alunos` (todos os que estiveram nela), `pessoas` (testemunhas e intervenientes) e `contactos` (feitos com o encarregado). Cada medida tem `id`, `ocorrenciaId`, `alunoId`, `descricao`, `estado` e `data`. Se o aluno não tiver ocorrências, a lista vem vazia. Responde 400 se faltar o número do aluno e 404 se o aluno não existir.
- `GET /api/resumo?de=2026-12-01&ate=2026-12-31`: devolve, para cada turma, o número de ocorrências e de alunos envolvidos no período. Os três perfis consultam. Responde 400 se faltar uma data ou se o início ficar depois do fim.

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

Este manual explica como usar a aplicação. A aplicação abre no navegador, no computador ou no telemóvel.

### Perfis

Cada conta tem um perfil. O perfil decide o que aparece no ecrã.

| Tarefa | Administrador | Coordenador de turno | Direcção |
|---|---|---|---|
| Ver turmas, alunos, encarregados, medidas, histórico e resumo | Sim | Sim | Sim |
| Criar e editar turmas | Sim | Não | Não |
| Registar alunos | Não | Sim | Não |
| Registar ocorrências | Não | Sim | Não |
| Registar medidas e mudar o estado delas | Não | Sim | Não |
| Registar e retirar encarregados | Não | Sim | Não |
| Registar contactos com os encarregados | Não | Sim | Não |

### Entrar e sair

1. Abre o endereço da aplicação no navegador.
2. Escreve o utilizador e a palavra-passe. O botão "Mostrar" deixa ver o que escreveste.
3. Carrega em Entrar. Aparece a página Turmas.

Para sair, carrega em Sair, no menu.

Atenção porque depois de 30 minutos sem uso, a aplicação pede para entrares outra vez. Depois de 5 entradas falhadas, esperas 5 minutos.

### Menu

O menu tem seis páginas: Turmas, Alunos, Ocorrências, Medidas, Histórico e Resumo.

### Turmas

A página mostra o nome, o turno, o curso e a classe de cada turma. Ver alunos abre a lista dos alunos dessa turma.

Para criar uma turma (Administrador):

1. Em Criar turma, escreve o nome, escolhe o turno e escreve o curso e a classe.
2. Carrega em Criar turma.

Para editar uma turma (Administrador):

1. Na linha da turma, carrega em Editar.
2. Muda os campos.
3. Carrega em Guardar alterações. Para desistir, carrega em Cancelar.

### Alunos

Escolhe a turma para ver os alunos dela. Para procurar um aluno, escreve o nome na caixa Procurar por nome.

Para registar um aluno (Coordenador de turno):

1. Em Registar aluno, escreve o nome completo e o número de processo.
2. Escolhe a turma.
3. Carrega em Registar aluno.

Cada número de processo só existe uma vez.

Para registar o encarregado de educação (Coordenador de turno):

1. Escolhe a turma. A tabela mostra os encarregados de cada aluno.
2. Em Encarregado de educação, escreve o nome e o contacto, ou escolhe um encarregado que já existe. O contacto tem 9 algarismos, com +244 à frente se quiseres.
3. Marca os alunos a seu cargo e carrega em Guardar encarregado.

Cada aluno tem no máximo dois encarregados. Para corrigir um engano, carrega em Retirar na tabela e regista de novo. Os contactos já feitos ficam guardados.

### Ocorrências

Só o Coordenador de turno regista ocorrências.

1. Escolhe a turma e marca os alunos envolvidos. Se mudares de turma, os alunos já marcados continuam escolhidos.
2. Confirma a data e a hora. A página preenche o momento actual. A data e a hora não ficam no futuro.
3. Em "O que aconteceu", escreve pelo menos uma frase, com 10 a 2000 caracteres.
4. Se houver testemunhas ou intervenientes, escreve o nome, escolhe a função e o tipo e carrega em Acrescentar pessoa.
5. Carrega em Registar ocorrência.

Depois de registada, a ocorrência não se edita nem se apaga. Lê o texto antes de gravar.

### Medidas

1. Escolhe a turma e o aluno. Aparecem as ocorrências dele.
2. Na ocorrência certa, escreve a medida em Nova medida, com pelo menos 5 caracteres.
3. Para aplicar a mesma medida a outros alunos dessa ocorrência, marca os nomes deles.
4. Carrega em Registar medida.

A medida começa como Pendente. Quando o aluno a cumprir, carrega em Marcar como cumprida. Se te enganaste, carrega em Marcar como pendente. Cada aluno tem a sua medida, por isso o estado muda um de cada vez.

### Histórico

Escolhe a turma e o aluno. Aparecem as ocorrências em que ele entrou, da mais recente para a mais antiga, com as testemunhas, os intervenientes, as medidas e o estado de cada uma.

Cada ocorrência diz se o encarregado já foi contactado. O coordenador regista um contacto no próprio cartão: escolhe quem foi contactado, a data e o modo, escreve o resumo da conversa e carrega em Registar contacto. O aluno precisa de ter encarregado, registado na página Alunos.

### Resumo

A página mostra, para cada turma, quantas ocorrências houve e quantos alunos entraram nelas. Começa com o mês actual. Para ver outro período, escolhe as duas datas e carrega em Ver resumo. Uma ocorrência com alunos de duas turmas conta nas duas.

### Quando algo corre mal

| Mensagem ou problema | O que fazer |
|---|---|
| Utilizador ou palavra-passe errados | Confirma os dados. A palavra-passe distingue maiúsculas de minúsculas. |
| Falhaste 5 vezes | Espera o tempo indicado e tenta outra vez. |
| A página volta ao ecrã de entrar | A sessão terminou. Entra outra vez. |
| Este aluno não tem ocorrências | Regista primeiro a ocorrência, na página Ocorrências. |
| O contacto tem de ter 9 algarismos | Escreve o número completo, sem letras. |
| O aluno já tem dois encarregados | Na página Alunos, carrega em Retirar num deles e regista o novo. |
| Para registar um contacto, falta o encarregado | Regista o encarregado na página Alunos. |
| Não foi possível ligar ao servidor | Confirma a ligação e avisa quem gere o servidor. |

## Relatório de testes

Por fazer.
