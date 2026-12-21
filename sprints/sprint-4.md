# Sprint 4 (14 a 17 de Dezembro de 2026)

Nota: fizemos a Planning e a reunião diária a 14/12/2026 e registámo-las no repositório a 15/12/2026, depois da meia-noite. A hora do registo é a do merge deste PR no GitHub.

Nota: a revisão, a retrospectiva e a reunião diária de 17/12/2026 foram registadas a 18/12/2026 às 00h07, depois da meia-noite. A hora do registo é a do merge do PR #54 no GitHub.

## Planeamento (14/12/2026)

Objectivo da Sprint: ter uma versão da aplicação que corre localmente, com entrada por palavra-passe e acesso por perfil, e com o registo e a consulta de turmas e alunos a gravar na base de dados MySQL.

Issues escolhidas:

- Modelo de dados: `database/schema.sql`, `database/seed.sql` e `docs/modelo-de-dados.md` (Dário). Issue nova, número: #32.
- Ligar o Java ao MySQL: pasta `lib/`, `util/Conexao.java` e `config.exemplo.properties` (Noélio). Issue nova, número: #33.
- Correcções do processo.md e do README (Paulo). Issue nova, número: #34.
- Protótipo da interface: esboços dos ecrãs de entrar, registar aluno e registar ocorrência, em `docs/prototipo` (Paulo). Issue nova, número: #35.
- Páginas de entrar, turmas e alunos: HTML, CSS e JavaScript na pasta `frontend` (Paulo). Issue nova, número: #36.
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

- Nenhum commit directo no main. O Dário activa a protecção do ramo main nas definições do repositório. Data de activação: 14/12/2026.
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

### 17/12/2026

- Noélio: Fiz: Juntei o PR #52, por isso o #17 e o #16 ficaram no main. Fiz o #18, o registo de uma ocorrência com vários alunos. Criei as tabelas, o modelo, o DAO com transacção e o controlador, que só deixa o Coordenador de turno registar. O PR está em revisão com o Dário. Vou fazer: Acompanhar a revisão do Dário no PR do #18, gravar o vídeo da demonstração e enviá-lo ao coordenador, preencher a minha parte do sprint-4.md e pôr a tag sprint-4 quando o PR do fecho estiver juntado. Impedimentos: O #18 esperou pelo #16, que só ficou juntado às 22h.


- Dário: Fiz: Acabei o #16. Fiz a classe Utilizador, o UtilizadorDao, a Sessao e o EntrarController, e liguei os endereços /api/entrar, /api/eu e /api/sair no Main. Fiz o TurmasController e o AlunosController verificarem o perfil: o Administrador cria e edita turmas, o Coordenador de turno regista alunos e os três perfis consultam. Actualizei o README com a entrada, as contas de teste e as regras de acesso. Testei com as três contas no navegador e no PowerShell, com 16 pedidos, e abri o PR #52 do #16 com Closes #16. Vou fazer: Escrever a revisão e a retrospectiva da Sprint 4 e actualizar o Desafio a vigiar no processo.md. Rever os PRs do Noélio que abrirem hoje. Fazer a Planning da Sprint 5 a 18/12. Impedimentos: Nenhum. Preciso que o Paulo reveja o PR do #16 hoje, porque o Noélio espera pelo merge para continuar.

- Paulo: Fiz: Revi o PR #52 do Dário, o do #16. Escrevi no sprint-4.md a reunião diária, a revisão, a retrospectiva e as medidas de fluxo da Sprint 4, a partir do rascunho do Dário. Vou fazer: Ligar as páginas à API real, agora que o #16 e o #17 estão no main: pôr SIMULAR = false no api.js e trocar os nomes dos campos para os do servidor (nomeUtilizador, palavraPasse, numeroProcesso e turmaId). Fazer a captura do quadro e guardá-la em docs/quadros/sprint4.png. Impedimentos: Nenhum.

## Contribuições e revisões da Sprint 4

Plano de 14/12/2026. A 17/12 confirmamos o que cada um fez e corrigimos o que mudou.

- Noélio: Contribuição: código (a ligação do Java ao MySQL e o backend de turmas e alunos, #17) e documentação (o ficheiro desta sprint). Revisão de código a um colega: os PRs do Paulo.
- Dário: Contribuição: código (o schema.sql, o seed.sql e o Hash.java do modelo de dados, e a entrada com palavra-passe e perfis, #16) e documentação (o modelo de dados, a secção da entrada no README, a revisão, a retrospectiva e as medidas de fluxo). Revisão de código a um colega: todos os PRs do Noélio desta sprint, entre eles o #46.
- Paulo: Contribuição: código (as páginas de entrar, turmas e alunos) e documentação (o protótipo, as correcções do processo.md e do README e o registo das reuniões diárias). Revisão de código a um colega: os PRs do Dário.

## Revisão da Sprint 4 (17/12/2026)

Hoje revimos o que fizemos na Sprint 4 e falámos do trabalho de cada um. Presentes: o Noélio, o Dário e o Paulo. Não definimos hoje os novos objectivos. Fazemos isso na Planning da Sprint 5.

Cumprimos o Objectivo da Sprint. A aplicação corre localmente, entra-se com palavra-passe, cada perfil vê só o que lhe cabe e as turmas e os alunos gravam-se na base de dados MySQL.

Concluímos estas issues:

- #32 Modelo de dados (PRs #39 e #42)
- #33 Ligar o Java ao MySQL (PR #46)
- #36 Páginas de entrar, turmas e alunos (PR #47)
- #16 Entrar com palavra-passe e ver só o que o perfil permite (PR #52)
- #17 Registar e consultar turmas e alunos (PR #50)
- #34 Correcções do processo.md e do README (PRs #37 e #38)
- #35 Protótipo da interface (PR #41)
- #40 Registo da reunião diária de 15/12 (PR #43)
- #44 Registo da reunião diária de 16/12 (PR #49)

No fim da Sprint 4 ficaram três issues por concluir:

- #18 Registar uma ocorrência com vários alunos (PR #53, juntado a 18/12/2026 às 09h50)
- #48 Revisão do quadro da Sprint 3 (não estava em Concluído no quadro no fim da sprint)
- #51 Registo da reunião diária, da revisão e da retrospectiva da Sprint 4 (PR #54, juntado a 18/12/2026 às 00h07)

O #18 entrou em curso a 17/12 e estava em revisão no fim da sprint. O plano dizia que ele só entrava se o #16 e o #17 estivessem em revisão até 16/12, e os dois só chegaram à revisão a 17/12. Pela nossa Definição de Pronto, um item que não está pronto no fim da sprint não faz parte do Incremento. O Noélio decide na Planning da Sprint 5 como contamos o #18.

O que foi demonstrado: a entrada com os três perfis, o menu de cada perfil, a consulta de turmas e de alunos e o registo de um aluno pelo Coordenador de turno.

Demonstração enviada ao coordenador de turno: Demonstração enviada ao coordenador de turno: enviada a 21/12/2026 às 23:18 no WhatsApp, já na Sprint 5. O vídeo tem menos de 2 minutos. Mostra a entrada com os três perfis, o que cada perfil vê, a consulta de turmas e de alunos e o registo de um aluno pelo coordenador de turno.

Retorno do coordenador de turno: até ao fecho da Sprint 5, a 21/12/2026, não chegou resposta. O Noélio representou o coordenador. O que está bom: A entrada dá uma mensagem clara quando os dados estão errados, e cada perfil só vê e altera o que lhe cabe. O que pode  mudar é que: A página das turmas só cria turmas e não as edita. A página dos alunos só filtra por turma e não por nome.


Quadro da Sprint 4, tirado antes de o PR #54 entrar no main:

![Quadro da Sprint 4 no fim da sprint](../docs/quadros/Sprint4.png)

No quadro, o #18 está em Em revisão e o #51 está em Em Curso. A #48 não está em Concluído. As outras 9 issues estão em Concluído.

## Medidas de fluxo da Sprint 4

| Sprint | Trabalho em curso (máximo) | Débito | Idade do mais antigo em curso | Tempo de ciclo de 3 issues |
|---|---|---|---|---|
| 4 | 3 | 9 | O #18 e o #51, com 1 dia cada | #16: 2 dias, #17: 2 dias, #36: 2 dias |

Interpretação: Concluímos 9 issues em 4 dias. O trabalho em curso chegou a 3 cartões ao mesmo tempo, contando o que esperava revisão. Nos dias com mais cartões, um já estava concluído quando outro entrava em curso. As issues de que temos as datas demoraram 1 a 2 dias. O #48 não foi concluído, por isso não tem tempo de ciclo. Do #33 sabemos que o PR #46 abriu a 16/12 às 20h55 e foi juntado às 21h51 do mesmo dia. Não temos a data em que o cartão do #33 entrou em Em Curso, por isso o tempo de ciclo do #33 não está medido. O modelo de dados voltou uma vez de Em revisão para Em Curso, porque o primeiro PR só levava o schema.sql. No fim da sprint ficaram três itens por concluir: o #18 em revisão, o #51 em curso e o #48, que não estava em Concluído. O #51 fechou às 00h07 de 18/12 e o #18 às 09h50 de 18/12, já na Sprint 5. Na Sprint 5 vamos abrir os PRs mais cedo e fechar até ao segundo dia as issues de que as outras dependem.

## Retrospectiva da Sprint 4 (17/12/2026)

O que correu bem: cumprimos o Objectivo da Sprint. O Paulo escreveu as páginas contra os endereços da API que combinámos no Planeamento. O main esteve protegido desde 14/12, e todo o trabalho entrou por PR.

O que correu mal: o #16 e o #17 dependiam do modelo de dados e da ligação ao MySQL, e a ligação só entrou no main a 16/12. O trabalho do #16 começou a 16/12 e o PR abriu a 17/12, o último dia. A regra pedia o PR no dia em que o trabalho começa. Por isso o #18 só começou no último dia e ficou em revisão no fim da sprint. O registo do fecho da sprint também só entrou no main às 00h07 de 18/12, depois da meia-noite. O Dário fez as tarefas dele do fecho mais cedo e escreveu a revisão, a retrospectiva e as medidas de fluxo a 17/12, antes de as issues estarem concluídas. Assumiu que o #18 e o #51 terminavam nesse dia. Não terminaram. O texto e as medidas davam o #18 como concluído, e tivemos de os corrigir a 18/12. Os endereços de turmas e de alunos também ficaram abertos a quem não tinha entrado, até o #16 chegar ao main. Além disso, as páginas e o servidor usavam nomes de campos diferentes: as páginas usavam utilizador e palavra_passe, e o servidor usa nomeUtilizador e palavraPasse, porque os nomes dos campos não foram combinados no Planeamento. O Paulo troca os nomes na Sprint 5.

Desafio a vigiar: o limite de 3 cartões em Em Curso cumpriu-se. O máximo de cartões em Em Curso foi 3. Na medida do trabalho em curso contámos também os cartões em Em revisão, e o máximo foi igualmente 3.

O que vamos mudar na Sprint 5:
1. Abrir o PR como rascunho (Draft) no dia em que o trabalho começa, para cumprirmos a regra do PR no próprio dia.
2. Fechar até ao segundo dia da sprint as issues de que as outras dependem, e dizer no Planeamento quais são.
3. Cada endereço novo da API chama o Sessao.exigir desde o primeiro commit, com o perfil certo.
4. Limpar a indentação e as linhas em branco dos controllers antes da entrega. Responsável: o Dário, na Sprint 5.
5. Só o Paulo regista as reuniões diárias e controla as alterações aos ficheiros das sprints. O Dário e o Noélio mandam-lhe as linhas e orientam o que ele escreve. Escrevemos isto no processo.md.

## Uso da IA na Sprint 4

- Dário, 15/12: Usei o Claude para me ajudar com os comandos que criam as tabelas, com os tipos de dados do MySQL e com a forma de correr o ficheiro. Li as explicações, corri o schema.sql duas vezes no MySQL e confirmei as tabelas com SHOW TABLES e DESCRIBE.
- Paulo, 15/12: Usei a ferramenta de design do Claude para criar os esboços do protótipo e o Claude para me guiar nos comandos de Git e nos PRs. Revi o PDF e confirmei que cada ecrã tem os campos com etiqueta, os botões e uma mensagem de erro.
- Noélio, 15/12: Usei o Claude para escrever o rascunho do planeamento e do ficheiro sprint-4.md, para dividir as tarefas entre os três e para escrever os textos das issues e as mensagens para o Dário e o Paulo. Pedi-lhe também que explicasse as regras do quadro, a protecção do ramo main e os comandos do Git para ver versões antigas. Li os textos e pedi correcções quando faltava algo, como a tarefa da reunião diária.
- Dário, 16/12: Usei a IA para me ajudar a escrever a primeira versão do Hash.java, porque eu não sabia como ia funcionar. Ela corrigiu alguns erros, gerou os dados fictícios do seed.sql e organizou o texto do modelo-de-dados.md. Pedi-lhe as principais ideias sobre o sal e o hash e porque se usam. Li os textos, compilei o código e corri os scripts no MySQL.
- Paulo, 16/12: Usei o Claude para escrever a primeira versão das páginas (HTML, CSS e JavaScript) a partir do protótipo e para me guiar nos comandos de Git e nos PRs. Li o código, corri o servidor e testei as páginas com as três contas de teste.
- Noélio, 16/12: Usei o Claude para escrever a primeira versão do código da ligação ao MySQL (Conexao.java e config.exemplo.properties) e do backend de turmas e alunos (os modelos, os DAOs e os controladores). Pedi-lhe também os textos do README, dos PRs e das linhas da reunião diária. O Claude leu os ficheiros do projecto na minha pasta para ver o estado do código. Li o código, compilei, corri o servidor e testei os endereços da API. O Claude não abriu issues nem PRs.
- Dário, 17/12: Usei o Claude para me explicar para que servem as pastas controller, dao, model e util, e para escrever a primeira versão do UtilizadorDao, da Sessao e do EntrarController, sempre com a ideia primeiro e o código depois. Usei-o também para escrever as linhas que verificam o perfil no TurmasController e no AlunosController, para preparar o VS Code para o Java e para organizar o texto do README. Li as explicações, compilei o código e testei a entrada com as três contas, no navegador e no PowerShell.
- Paulo, 17/12: Usei o Claude para me ajudar a rever o PR #52 do Dário (#16): ele compilou o código, correu o servidor com as três contas de teste e verificou as permissões de cada perfil, o sair e o cookie da sessão. Pedi-lhe também um guia para repetir esses testes na consola do navegador e usei-o para aplicar no sprint-4.md o rascunho de fecho da Sprint 4, sem mudar a estrutura do ficheiro. Testei a entrada com diferentes utilizadores, tentei aceder sem ter a sessão iniciada e tentei entrar com credenciais inválidas.
- Noélio, 17/12: Usei o Claude para escrever a primeira versão do código do #18 (as tabelas ocorrencia e ocorrencia_aluno, o modelo, o DAO com transacção e o controlador, ligado ao Sessao do Dário) e para actualizar o modelo-de-dados.md e o README. Pedi-lhe também os comandos curl para testar e ajuda com os erros que apareceram, como o import em falta no Ocorrencia.java. O Claude leu o código do #16 para ligar o controlador à verificação de perfil. Li o código, corri o schema.sql, compilei, arranquei o servidor e testei o endereço com a conta do coordenador.
