# Sprint 4 (14 a 17 de Dezembro de 2026)

Nota: fizemos a Planning e a reunião diária a 14/12/2026 e registámo-las no repositório a 15/12/2026, depois da meia-noite. A hora do registo é a do merge deste PR no GitHub.

## Planeamento (14/12/2026)

Objectivo da Sprint: ter uma versão da aplicação que corre localmente, com entrada por palavra-passe e acesso por perfil, e com o registo e a consulta de turmas e alunos a gravar na base de dados MySQL.

Issues escolhidas:

- Modelo de dados: `database/schema.sql`, `database/seed.sql` e `docs/modelo-de-dados.md` (Dário). Issue nova, número: Por preencher.
- Ligar o Java ao MySQL: pasta `lib/`, `util/Conexao.java` e `config.exemplo.properties` (Noélio). Issue nova, número: Por preencher.
- Correcções do processo.md e do README (Paulo). Issue nova, número: Por preencher.
- Protótipo da interface: esboços dos ecrãs de entrar, registar aluno e registar ocorrência, em `docs/prototipo` (Paulo). Issue nova, número: Por preencher.
- Páginas de entrar, turmas e alunos: HTML, CSS e JavaScript na pasta `frontend` (Paulo). Issue nova, número: Por preencher.
- #16 Entrar com palavra-passe e ver só o que o perfil permite: a entrada, a sessão e o acesso por perfil no servidor (Dário)
- #17 Registar e consultar turmas e alunos: os modelos, os endereços da API e a gravação na base de dados (Noélio)
- #18 Registar uma ocorrência com vários alunos. Entra na sprint só se o #16 e o #17 estiverem em revisão até 16/12. O Noélio, como Product Owner, decide nesse dia. (Noélio)

Capacidade: somos três e trabalhamos 3h a 4h por dia, em média. A sprint tem 4 dias, e o primeiro dia já vai a meio. Por isso o Objectivo da Sprint não inclui o #18. As issues novas desta Planning são pequenas e abrem o caminho ao #16 e ao #17. O âmbito é clarificado e renegociado com o Product Owner à medida que aprendemos mais. O Objectivo da Sprint não muda.

Como vamos fazer:

| Issue | Quem | Revisor | Primeiro passo | Depende de |
|---|---|---|---|---|
| Modelo de dados | Dário | Paulo | Instalar o MySQL 8 e escrever o `schema.sql` | Nada. O #16 e o #17 dependem desta |
| Ligar o Java ao MySQL | Noélio | Dário | Pôr os jars em `lib/` e escrever a classe `Conexao` | Nada para escrever. O teste usa o `schema.sql` |
| Correcções do processo.md e do README | Paulo | Noélio | Corrigir o topo do README e pôr a imagem do quadro no processo.md | Nada |
| Protótipo da interface | Paulo | Noélio | Esboçar o ecrã de entrar e o de registar aluno | Nada |
| Páginas de entrar, turmas e alunos | Paulo | Noélio | Escrever as páginas contra os endereços da API combinados | O protótipo. Liga à API real quando o #16 e o #17 estiverem prontos |
| #16 Entrar com palavra-passe | Dário | Paulo | Escrever o `EntrarController`, o hash da palavra-passe e a sessão | O modelo de dados e a ligação ao MySQL |
| #17 Turmas e alunos | Noélio | Dário | Escrever os modelos Turma e Aluno e os endereços da API | O modelo de dados e a ligação ao MySQL |

Endereços da API combinados, para o Paulo escrever as páginas ao mesmo tempo que o backend:

- POST /api/entrar
- GET /api/eu
- POST /api/sair
- GET /api/turmas
- POST /api/turmas
- GET /api/alunos?turma=ID
- POST /api/alunos

As respostas vão em JSON. Os erros usam o formato {"erro": "texto que explica como corrigir"}, com os códigos 400, 401 e 403.

Revisões de código desta sprint: o Dário revê os PRs do Noélio. O Noélio revê os PRs do Paulo. O Paulo revê os PRs do Dário. Cada um faz pelo menos uma revisão.

Regras para esta sprint:

- Nenhum commit directo no main. O Dário activa a protecção do ramo main nas definições do repositório. Data de activação: Por preencher.
- Em Curso tem no máximo 3 cartões.
- Cada PR abre-se no dia em que o trabalho começa, e o colega revê no mesmo dia.
- A Definição de Pronto é a do processo.md, com os oito pontos.

Fecho da sprint, 17/12: o Noélio grava o vídeo da demonstração e põe a tag `sprint-4`. O Dário escreve a revisão e a retrospectiva e actualiza a secção «Desafio a vigiar» do processo.md. O Paulo faz as medidas de fluxo e a captura do quadro. Cada um escreve a sua contribuição e a revisão que fez.

Plano da revisão da sprint: a 17/12 mostramos o que corre localmente, com a entrada por perfil e o registo de alunos. Enviamos ao coordenador de turno um vídeo curto, de 1 a 2 minutos, no WhatsApp. Se não houver retorno, o Noélio representa o coordenador.

## Reuniões diárias

### 14/12/2026

- Noélio: Fiz: a Planning da Sprint 4. Vou fazer: a ligação do Java ao MySQL e depois o backend de turmas e alunos (#17). Impedimentos: nenhum
- Dário: Fiz: a Planning da Sprint 4. Vou fazer: instalar o MySQL 8 e escrever o schema.sql, depois a entrada com perfis (#16). Impedimentos: nenhum
- Paulo: Fiz: a Planning da Sprint 4. Vou fazer: corrigir o processo.md e o README, esboçar o protótipo e depois escrever as páginas. Impedimentos: nenhum

### 15/12/2026

- Noélio: Fiz: editei e adicionei as issues. Vou fazer: Escrever os modelos Turma e Aluno e os endereços da API. Impedimentos: Estava ocupado com atividades desportivas
- Dário: Fiz: Instalei o MySQL 8.4, criei a base caderneta e o utilizador caderneta. Escrevi o database/schema.sql com as tabelas utilizador, turma e aluno. Testei o ficheiro duas vezes no MySQL e abri o PR do #32. Preciso da tua revisão. Vou fazer: Rever os PRs do Noélio. Escrever o util/Hash.java, o seed.sql e o docs/modelo-de-dados.md para fechar o #32. Começar o #16 na branch 16-entrar. Impedimentos: Nenhum.
- Paulo: Fiz: Esbocei os ecrãs de entrar, registar aluno e registar ocorrência e guardei o PDF em docs/prototipo. Abri o PR do protótipo (#41). Corrigi o README e o processo.md (PRs #37 e #38, já juntados). Vou fazer: corrigir a imagem do quadro no sprint-3.md e começar as páginas de entrar, turmas e alunos a partir do protótipo. Impedimentos: nenhum.

### 16/12/2026

- Noélio: Fiz: Terminei o #33. Criei o util/Conexao.java, a pasta lib com o driver do MySQL e o Gson e o config.exemplo.properties. O /api/saude mostra agora se a base de dados responde ou não. Actualizei o README com os comandos novos. O PR foi juntado. Revi o PR do Paulo. Vou fazer: Escrever o backend para registar turmas e alunos (#17) na branch 17-turmas-alunos e abrir o PR para o Dário rever. Impedimentos: Nenhum.

- Dário: Fiz: Terminei a #32. Fiz o Hash.java, o seed.sql e o docs/modelo-de-dados.md e abri o PR #42 com Closes #32. Revi o PR #46 do Noélio. Compilei, corri o servidor, o /api/saude respondeu com baseDeDados ok e dei o Approve. Vou fazer: Começar a #16 (entrar). Preparar a revisão e a retrospectiva da Sprint 4. Impedimentos: Nenhum.

- Paulo: Fiz: Escrevi as páginas de entrar, turmas e alunos (index.html, turmas.html, alunos.html, css/estilo.css e js) a partir do protótipo. Testei-as no navegador, em computador e em telemóvel, com os dados do seed.sql, e abri o PR #47 com Closes #36. Vou fazer: confirmar com o Dário e o Noélio os campos JSON da API, corrigir a imagem do quadro no sprint-3.md e ligar as páginas à API real quando o #16 e o #17 estiverem no main. Impedimentos: nenhum.

## Contribuições e revisões da Sprint 4

Plano de 14/12/2026. A 17/12 confirmamos o que cada um fez e corrigimos o que mudou.

- Noélio: Contribuição: código (a ligação do Java ao MySQL e o backend de turmas e alunos, #17) e documentação (o ficheiro desta sprint). Revisão de código a um colega: os PRs do Paulo.
- Dário: Contribuição: código (a entrada com palavra-passe e perfis, #16) e documentação (o modelo de dados, a revisão e a retrospectiva). Revisão de código a um colega: os PRs do Noélio.
- Paulo: Contribuição: código (as páginas de entrar, turmas e alunos) e documentação (o protótipo, as correcções do processo.md e do README e o registo das reuniões diárias). Revisão de código a um colega: os PRs do Dário.

## Revisão da Sprint 4 (17/12/2026)

O que foi demonstrado: Por preencher.

Demonstração enviada ao coordenador de turno: Por preencher.

Retorno do coordenador de turno: Por preencher.

Quadro da Sprint 4: Por preencher.

## Medidas de fluxo da Sprint 4

| Sprint | Trabalho em curso (máximo) | Débito | Idade do mais antigo em curso | Tempo de ciclo de 3 issues |
|---|---|---|---|---|
| 4 | Por preencher | Por preencher | Por preencher | Por preencher |

Interpretação: Por preencher.

## Retrospectiva da Sprint 4 (17/12/2026)

O que correu bem: Por preencher.

O que correu mal: Por preencher.

Desafio a vigiar: Por preencher.

O que vamos mudar na Sprint 5: Por preencher.

## Uso da IA na Sprint 4

- Dário, 15/12: Usei o Claude para me ajudar com os comandos que criam as tabelas, com os tipos de dados do MySQL e com a forma de correr o ficheiro. Li as explicações, corri o schema.sql duas vezes no MySQL e confirmei as tabelas com SHOW TABLES e DESCRIBE.
- Paulo, 15/12: Usei a ferramenta de design do Claude para criar os esboços do protótipo e o Claude para me guiar nos comandos de Git e nos PRs. Revi o PDF e confirmei que cada ecrã tem os campos com etiqueta, os botões e uma mensagem de erro.
- Dário, 16/12: Usei a IA para me ajudar a escrever a primeira versão do Hash.java, porque eu não sabia como ia funcionar. Ela corrigiu alguns erros, gerou os dados fictícios do seed.sql e organizou o texto do modelo-de-dados.md. Pedi-lhe as principais ideias sobre o sal e o hash e porque se usam. Li os textos, compilei o código e corri os scripts no MySQL.
- Paulo, 16/12: Usei o Claude para escrever a primeira versão das páginas (HTML, CSS e JavaScript) a partir do protótipo e para me guiar nos comandos de Git e nos PRs. Li o código, corri o servidor e testei as páginas com as três contas de teste.
- Noélio: Por preencher.
