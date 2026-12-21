# Sprint 5 (18 a 21 de Dezembro de 2026)

Nota: a 18/12/2026, o dia 1 de 4, não registámos nada. Não fizemos o planeamento nem a reunião diária. Só começamos o trabalho nas issues a 20/12/2026, o dia 3 de 4. O planeamento e a reunião diária abaixo são de 19/12/2026 e registámo-los no repositório a 19/12/2026. A hora do registo é a do merge deste PR no GitHub.

## Planeamento (19/12/2026)

Objectivo da Sprint: ter os cinco módulos do produto mínimo a funcionar localmente, com o registo das medidas aplicadas, a consulta do histórico do aluno e as páginas das ocorrências, das medidas e do histórico.

Issues escolhidas:

- #19 Registar a medida aplicada a uma ocorrência: a tabela, o modelo, o DAO, o controlador e a gravação na base de dados (Noélio)
- #20 Consultar o histórico de ocorrências de um aluno: a consulta das ocorrências e das medidas de um aluno no servidor (Dário)
- #55 Correcções do fecho da Sprint 4: o sprint-4.md e o processo.md (Paulo)
- #56 Ligar as páginas à API real (Paulo)
- #57 Páginas das ocorrências: registar uma ocorrência com vários alunos (Paulo)
- #58 Plano e relatório de testes no README (Paulo)
- #59 Página das medidas (Noélio)
- #60 Manual do utilizador no README (Noélio)
- #61 Demonstração da Sprint 4 ao coordenador de turno (Noélio)
- #62 Página do histórico do aluno (Dário)
- #63 Limpeza do repositório: .gitignore e indentação dos controllers (Dário)
- #64 Acessibilidade e telemóvel: verificar todas as páginas (Dário)
- #65 Registo do planeamento e da reunião diária de 19/12/2026 (Paulo)

Capacidade: somos três e trabalhamos 3h a 4h por dia, em média. A sprint tem 4 dias, e perdemos o primeiro e o segundo. Ficam o dia 20 e o dia 21/12, ou seja, de 18h a 24h para os três. Os dias 22 e 23 ficam para o relatório e o envio. São 13 issues. O Noélio e o Dário têm 4 cada um, e o Paulo tem 5. O Objectivo da Sprint fica nos dois módulos que faltam do produto mínimo. Os pedidos #21 a #24 ficam fora e só entram se sobrar tempo. Se o tempo não chegar, o Noélio decide o que sai da sprint. O que não ficar pronto volta ao backlog do produto, como diz a Definição de Pronto. O âmbito é clarificado e renegociado com o Product Owner à medida que aprendemos mais. O Objectivo da Sprint não muda.

Como vamos fazer:

| Issue | Quem | Revisor | Primeiro passo | Depende de |
|---|---|---|---|---|
| #55 Correcções do fecho da Sprint 4 | Paulo | Noélio | Mover a imagem do quadro com git mv e aplicar o correccoes-sprint-4.md | Nada |
| #19 Registar a medida | Noélio | Dário | Acrescentar a tabela `medida` ao `schema.sql` e escrever o modelo, o DAO e o controlador | O #18, que já está no main. O #20, o #59 e o #56 dependem desta |
| #20 Histórico do aluno | Dário | Paulo | Escrever a consulta das ocorrências de um aluno | O #18. A parte das medidas espera o #19 |
| #57 Página das ocorrências | Paulo | Noélio | Escrever a página contra o POST /api/ocorrencias e o GET /api/alunos?turma=ID, que já existem | Nada |
| #59 Página das medidas | Noélio | Dário | Escrever a página contra os endereços das medidas combinados abaixo | O #19, para ligar à API real |
| #62 Página do histórico | Dário | Paulo | Escrever a página contra o endereço do histórico combinado abaixo | O #20, para ligar à API real |
| #56 Ligar as páginas à API real | Paulo | Noélio | Ligar a página das ocorrências e, depois, as das medidas e do histórico | O #19, o #20, o #57, o #59 e o #62 |
| #63 Limpeza do repositório | Dário | Paulo | Acrescentar o .gitignore e acertar a indentação e as linhas em branco do TurmasController e do AlunosController | Nada |
| #64 Acessibilidade e telemóvel | Dário | Paulo | Verificar com o teclado e no telemóvel as páginas que já existem | As páginas novas, no dia 21/12 |
| #60 Manual do utilizador | Noélio | Dário | Escrever os passos de cada perfil com as páginas que já existem | As páginas novas, no dia 21/12 |
| #58 Plano e relatório de testes | Paulo | Noélio | Listar os casos de teste da entrada, das turmas, dos alunos e das ocorrências | O #19 e o #20, para os casos das medidas e do histórico |
| #61 Demonstração da Sprint 4 | Noélio | Dário | Mostrar ao coordenador de turno o que a Sprint 4 entregou e apontar o retorno | Nada. O resultado vai para o sprint-4.md |
| Registo do planeamento e da reunião diária | Paulo | Dário | Escrever o sprint-5.md com as linhas que os colegas mandam | Nada |

Ordem dos dois dias:

- 20/12: o Paulo faz as correcções do #55 e começa o #57. O Noélio faz o #19 e envia a demonstração da #61, para o retorno chegar a tempo. O Dário faz o #20, a começar pelas ocorrências, e o #63. Cada um abre o PR como rascunho no dia em que começa.
- 21/12: o #19 entra no main até ao meio-dia, e o Dário junta as medidas ao #20. Depois escrevemos as páginas das medidas e do histórico, o Paulo liga as páginas à API real (#56) e o Dário verifica o teclado e o telemóvel (#64). No fim do dia escrevemos o manual (#60) e o relatório de testes (#58), e fazemos a revisão e a retrospectiva.

Endereços da API combinados, para as páginas serem escritas ao mesmo tempo que o servidor:

- GET /api/historico?aluno=ID: devolve o aluno, as ocorrências dele e as medidas de cada ocorrência. Os três perfis consultam.
- POST /api/medidas: regista uma medida. O corpo tem `ocorrenciaId`, `alunoId` e `descricao`. A medida começa com o estado Pendente. Só o Coordenador de turno regista.
- PUT /api/medidas/ID: muda o estado da medida. O corpo tem `estado`, que é Pendente ou Cumprida. Só o Coordenador de turno muda.

A página das ocorrências usa o POST /api/ocorrencias e o GET /api/alunos?turma=ID, que já existem. As respostas vão em JSON. Os erros usam o formato {"erro": "texto que explica como corrigir"}, com os códigos 400, 401, 403 e 404.

Revisões de código desta sprint: o Dário revê os PRs do Noélio. O Noélio revê os PRs do Paulo. O Paulo revê os PRs do Dário. Cada um faz pelo menos uma revisão. Os PRs do registo das reuniões diárias são do Paulo, e o Dário revê-os como Scrum Master.

Regras para esta sprint:

- Nenhum commit directo no main. A protecção do ramo main fica activa desde 14/12/2026.
- Em Curso tem no máximo 3 cartões, e cada um tem uma issue em curso de cada vez.
- Cada PR abre-se como rascunho (Draft) no dia em que o trabalho começa, e o colega revê no mesmo dia.
- Cada endereço novo da API chama o Sessao.exigir desde o primeiro commit, com o perfil certo.
- A Definição de Pronto é a do processo.md, com os oito pontos.
- Só o Paulo escreve nos ficheiros das sprints e controla as alterações. O Dário e o Noélio mandam-lhe as linhas da reunião diária até às 22h e orientam o que ele escreve. O Dário revê os PRs do registo das reuniões diárias, como Scrum Master.

Fecho da sprint, 21/12: o Noélio grava o vídeo da demonstração e põe a tag `sprint-5`. O Dário escreve a revisão e a retrospectiva, faz as medidas de fluxo e actualiza a secção «Desafio a vigiar» do processo.md. O Paulo faz a captura do quadro e regista tudo. Cada um manda ao Paulo a sua contribuição e a revisão que fez.

Plano da revisão da sprint: a 21/12 mostramos o que corre localmente, com o registo das ocorrências, o registo das medidas e o histórico do aluno. Enviamos ao coordenador de turno um vídeo curto, de 1 a 2 minutos, no WhatsApp. Se não houver retorno, o Noélio representa o coordenador.

## Reuniões diárias

### 19/12/2026

- Noélio: Fiz: Acrescentei as issues novas da Sprint 5 ao GitHub, com os critérios de aceitação de cada uma. Li e revi os critérios, como Product Owner, para ficarem como quero que o produto funcione. Vou fazer: Começar as minhas issues a 20/12. Primeiro o #19: decidir se a medida se liga ao aluno, escrever a tabela medida e abrir.
- Dário: Fiz: Revi o PR #53 do Noélio e escrevi a lista de correcções do fecho da Sprint 4 para o Paulo. Escrevi o rascunho do planeamento da Sprint 5. Vou fazer: O #20, a começar pelas ocorrências, depois o #63, o #62 e o #64. Rever os PRs do Noélio e os PRs do Paulo com o registo das reuniões diárias. Impedimentos: O dia 18/12 passou sem planeamento nem reunião diária. As correcções do fecho da Sprint 4 e as mudanças ao processo.md ainda não estão feitas. O #20 depende do #19 para a parte das medidas.
- Paulo: Fiz: Registei o fecho da Sprint 4 no sprint-4.md, e o PR #54 entrou no main às 00h07 de 18/12. Vou fazer: O #55, as correcções do fecho da Sprint 4, registar o planeamento e a reunião diária de hoje. Impedimentos: nenhum.

### 20/12/2026

- Noélio: Fiz: Hoje não avancei nas issues da Sprint 5. Vou fazer: Decidir de manhã o que sai da sprint, porque só falta um dia. Começar o #19 a 21/12: decidir se a medida se liga ao aluno, escrever a tabela medida e abrir o PR como rascunho. Falar com o coordenador sobre a continuação do projecto. Rever os PRs do Paulo. Impedimentos: Não trabalhei no projecto hoje.

- Dário: Fiz: Fiz a Limpeza do repositório (#63): pus o .DS_Store e o Thumbs.db no .gitignore e limpei a indentação e as linhas em branco do Main, do Utilizador e dos controllers de turmas e alunos. Enviei o ramo para o GitHub e abri o PR para o Paulo rever. Vou fazer: O #20, a começar pelo endereço que lista as ocorrências de um aluno, e abrir o PR como rascunho no mesmo dia. Rever os PRs do Noélio. Impedimentos: Só falta um dia para o fim da sprint e o #20 ainda não começou.

- Paulo: Fiz: Preparei a ligação das páginas de entrar, turmas e alunos à API real, no #56. Pus o SIMULAR em false e troquei os nomes dos campos para os do servidor: nomeUtilizador, palavraPasse, numeroProcesso e turmaId. Criei a base de dados caderneta no meu MySQL, com os dados de teste, e corri o servidor. O endereço /api/saude deu ok. Vou fazer: Abrir o PR do #56 com entrar, turmas e alunos, depois de testar as três contas no navegador. Acabar o #55, que falta mover a imagem do quadro da Sprint 4 e corrigir o link no sprint-4.md. Escrever a página das ocorrências (#57). Ligar as páginas das ocorrências, das medidas e do histórico à API real, quando o #19 e o #20 entrarem no main. Escrever o plano e o relatório de testes (#58). Fazer a captura do quadro e registar a revisão e a retrospectiva. Impedimentos: Perdi tempo a preparar o MySQL no meu computador. Ele escutava na porta 3305 e não tinha a base de dados do projecto. O config.exemplo.properties traz o url partido em duas linhas. A ligação das páginas das ocorrências, das medidas e do histórico depende do #19, do #20, do #57, do #59 e do #62, e nenhum está no main.

### 21/12/2026

- Dário: Fiz: Escrevi o #20: o endereço GET /api/historico?aluno=ID, que devolve o aluno e as ocorrências dele, da mais recente para a mais antiga. Testei-o no PowerShell, com sessão e sem sessão. Abri o PR #72 como rascunho e passei-o a pronto para revisão. Revi o PR #73 do Noélio (#19). Corri o schema.sql no meu MySQL e o DROP da tabela ocorrencia_aluno falhou com o erro 3730, porque a tabela medida depende dela. O Noélio trocou a ordem dos DROP e o PR entrou no main às 22h34. Juntei o main ao ramo do #20 e resolvi os conflitos do README e do Main. Vou fazer: Rever o PR do Paulo com o registo de hoje e juntá-lo. Escrever a revisão, a retrospectiva e as medidas de fluxo da Sprint 5 e mandá-las ao Paulo. Começar o relatório do Lab 02. Impedimentos: O #20 ficou só com as ocorrências, porque as medidas esperavam o #19, que só entrou no main às 22h34. O #62 depende do #20 e não cabe nesta sprint. O Noélio decide o que sai da sprint e se o #20 se divide em duas issues.

- Noélio: Fiz: Fiz o #19, o registo das medidas: a tabela medida, o modelo, o DAO e o controlador, com o POST /api/medidas e o PUT /api/medidas/ID, só para o Coordenador de turno. Testei com o curl e vi a medida gravada na tabela. Abri o PR #73 e documentei os dois endereços no README. Corrigi no schema.sql a ordem dos DROP que o Dário apontou na revisão. O Dário aprovou e juntei o PR #73 ao main às 22h34, por isso o #19 ficou concluído. Gravei o vídeo da demonstração da Sprint 4 e enviei-o ao coordenador de turno às 23:18 (#61). Criei a issue #75 do registo da reunião diária, da revisão e da retrospectiva da Sprint 5. Vou fazer: Registar no sprint-4.md o retorno do coordenador quando chegar.. Preparar com o Dário e o Paulo o relatório em PDF e o e-mail da entrega. Impedimentos: Não trabalhei no #19 a 20/12 e só o comecei no último dia da sprint, por isso o PR chegou à revisão às 22h. A correcção do schema.sql obrigou o PR a esperar mais uma aprovação.

- Paulo: Fiz: Preparei a página das ocorrências (#57). O coordenador de turno escolhe a turma, marca um ou mais alunos, escreve a data, a hora e o que aconteceu, e regista. Acrescentei a chamada Api.criarOcorrencia ao api.js e a ligação Ocorrências ao menu. Corri o servidor com o meu MySQL, registei uma ocorrência com vários alunos e vi as linhas nas tabelas ocorrencia e ocorrencia_aluno. Abri o PR do #57 e pedi a revisão ao Noélio. O PR #70, com a ligação das páginas de entrar, turmas e alunos à API real, entrou no main. Vou fazer: Escrever o plano e o relatório de testes (#58). Fazer a captura do quadro e registar a revisão e a retrospectiva. Ligar as páginas das medidas e do histórico à API real, se o #19 e o #20 entrarem no main. Impedimentos: O #19 e o #20 só começaram hoje e não estão no main. As páginas das medidas e do histórico (#59 e #62) dependem deles, e o #56 fica aberto sem essas páginas. A aplicação ainda não tem página para consultar as ocorrências registadas.

## Contribuições e revisões da Sprint 5

Plano de 19/12/2026. A 21/12 confirmamos o que cada um fez e corrigimos o que mudou.

- Noélio: Contribuição: código (o registo das medidas, #19, PR #73) e documentação (os endereços das medidas no README e a demonstração da Sprint 4, #61, que gravei e enviei ao coordenador de turno). Como Product Owner, criei as issues da Sprint 5 e a issue do fecho, a #75. O #59 e o #60 não ficaram prontos e voltam à lista do produto. Revisão de código a um colega: o PR #74 do Paulo (#57).
- Dário: Contribuição: código (o histórico do aluno só com as ocorrências, #20, e a limpeza do repositório, #63) e documentação (o rascunho do planeamento, as correcções do fecho da Sprint 4 para o Paulo aplicar, a revisão, a retrospectiva e as medidas de fluxo). Revisão de código a um colega: o PR #73 do Noélio e os PRs do Paulo que registam as reuniões diárias.
- Paulo: Contribuição: código (a página das ocorrências, #57, e a ligação das páginas de entrar, turmas e alunos à API real, #56) e documentação (as correcções do fecho da Sprint 4, #55, e o registo do planeamento, das reuniões diárias e do fecho da sprint, #65, #68 e #75). Revisão de código a um colega: o PR #72 do Dário.

## Revisão da Sprint 5 (21/12/2026)

Hoje revimos o que fizemos na Sprint 5 e falámos do trabalho de cada um. Presentes: o Noélio, o Dário e o Paulo.

Cumprimos só uma parte do Objectivo da Sprint. O servidor regista as medidas aplicadas (#19) e devolve o histórico de um aluno só com as ocorrências (#20). A página das ocorrências (#57) entrou no main. As páginas das medidas e do histórico não existem.

Concluímos estas issues:

- #55 Correcções do fecho da Sprint 4 (PR #66, 19/12 às 23h16)
- #65 Registo do planeamento e da reunião diária de 19/12 (PR #67, 19/12 às 23h51)
- #63 Limpeza do repositório (PR #69, 20/12 às 23h19)
- #68 Registo da reunião diária de 20/12 (PR #71, 20/12 às 23h47)
- #57 Páginas das ocorrências (PR #74, 21/12 às 22h12)
- #19 Registar a medida aplicada a uma ocorrência (PR #73, 21/12 às 22h34)
- #61 Demonstração da Sprint 4 ao coordenador de turno (PR #77, 21/12 às 23h49)

No fim do dia 21/12 ficaram por concluir estas issues:

- #20 Consultar o histórico de ocorrências de um aluno. O PR #72 entrou no main às 23h19, depois de o Paulo o rever. Devolve o aluno e as ocorrências dele. Faltam as medidas de cada ocorrência, porque o #19 só entrou no main às 22h34. O PR usa Refs e não Closes, por isso a issue fica aberta e o cartão fica em Em Curso.
- #56 Ligar as páginas à API real. Está em Por Fazer. O PR #70 ligou as páginas de entrar, turmas e alunos. Faltam as outras.
- #58 Plano e relatório de testes no README. Está em Por Fazer. O README ainda diz Por fazer.
- #59 Página das medidas. Está em Por Fazer e não tem PR.
- #60 Manual do utilizador no README. Está em Por Fazer. O README ainda diz Por fazer.
- #62 Página do histórico do aluno. Está em Por Fazer e não tem PR, porque depende do #20.
- #64 Acessibilidade e telemóvel. Está em Por Fazer e não tem PR.
- #75 Registo da reunião diária, da revisão e da retrospectiva da Sprint 5. Está em Em Curso e fecha com o PR do Paulo que regista este texto.

Pela nossa Definição de Pronto, as issues por concluir não fazem parte do Incremento e voltam ao backlog do produto. O Noélio decide quais entram na sprint seguinte e se o #20 se divide em duas issues.

O que foi demonstrado: o registo de uma ocorrência com vários alunos na página das ocorrências, o registo e a mudança de estado das medidas no servidor e o histórico do aluno só com as ocorrências.

Demonstração enviada ao coordenador de turno: enviada a 21/12/2026 às 23h18 no WhatsApp, já na Sprint 5. O vídeo tem menos de 2 minutos. Mostra a entrada com os três perfis, o que cada perfil vê, a consulta de turmas e de alunos e o registo de um aluno pelo coordenador de turno.

Retorno do coordenador de turno: até ao fecho da Sprint 5, a 21/12/2026, não chegou resposta. O Noélio representou o coordenador. O que está bom: A entrada dá uma mensagem clara quando os dados estão errados, e cada perfil só vê e altera o que lhe cabe. O que falta mudar: A página das turmas só cria turmas e não as edita. A página dos alunos só filtra por turma e não por nome.

Quadro da Sprint 5, tirado a 21/12 antes de o PR deste registo entrar no main:

![Quadro da Sprint 5 no fim da sprint](../docs/quadros/Sprint5.png)

No quadro, o #20 e o #75 estão em Em Curso. Em revisão não há cartões. Os 6 cartões em Por Fazer são o #56, o #58, o #59, o #60, o #62 e o #64. As outras 7 issues estão em Concluído.

## Medidas de fluxo da Sprint 5

| Sprint | Trabalho em curso (máximo) | Débito | Idade do mais antigo em curso | Tempo de ciclo de 3 issues |
|---|---|---|---|---|
| 5 | 3 | 6 | O #20 e o #75, com 1 dia cada | #19: 1 dia, #63: 1 dia, #57: 1 dia |

Interpretação: Concluímos 7 issues em 4 dias. Só duas são do produto, o #19 e o #57. As outras cinco são a limpeza do repositório, as correcções do fecho da Sprint 4, a demonstração da Sprint 4 e os registos de duas reuniões diárias. O trabalho em curso chegou a 2 cartões em Em Curso e, contando o cartão que esperava revisão, a 3. O limite de 3 cumpriu-se. As três issues de que temos as datas demoraram 1 dia cada, contando o dia em que o cartão passou a Em Curso. No fim da sprint ficaram 2 issues em curso, o #20 e o #75, e 6 em Por Fazer. O #75 fecha com o PR que regista este texto.

## Retrospectiva da Sprint 5 (21/12/2026)

O que correu bem: todo o trabalho entrou por PR e o main esteve protegido. A revisão apanhou um erro antes de ele chegar ao main. O schema.sql do #19 apagava as tabelas pela ordem errada e falhava ao recriar a base de dados, porque a tabela medida depende da ocorrencia_aluno. O Noélio trocou a ordem e o PR #73 entrou depois. Os endereços novos da API, o das medidas e o do histórico, chamam o Sessao.exigir desde o primeiro commit, como combinámos. O Dário fez a limpeza do repositório (#63), que vinha da retrospectiva da Sprint 4. O Paulo ligou as páginas de entrar, turmas e alunos à API real e trocou os nomes dos campos (PR #70).

O que correu mal: o dia 18/12 ficou sem planeamento nem reunião diária, e só começámos o trabalho nas issues a 20/12, o dia 3 de 4. A 20/12 o #19 não avançou. O #19 é a issue de que o #20, o #59 e o #56 dependem, e só entrou no main a 21/12 às 22h34, no último dia. A regra da Sprint 4 pedia para fechar até ao segundo dia as issues de que as outras dependem, e não a cumprimos. A demonstração ao coordenador de turno, que passou da Sprint 4 para esta, só foi enviada a 21/12 às 23h18, no último dia. Por isso as páginas das medidas e do histórico não começaram, e o #20 ficou só com as ocorrências. Cinco issues ficaram sem nenhum PR aberto: #58, #59, #60, #62 e #64. O MySQL de dois de nós estava desactualizado ou mal configurado, e perdemos tempo a descobrir porquê. Os registos das reuniões diárias de 19/12 e de 20/12 entraram no main às 23h51 e às 23h47, perto da meia-noite.

Desafio a vigiar: o limite de 3 cartões em Em Curso cumpriu-se. O máximo de cartões em Em Curso foi 2. A medida do trabalho em curso deu 3, contando também os cartões em Em revisão.

O que vamos mudar depois da Sprint 5:

1. Escrever a revisão, a retrospectiva e as medidas de fluxo só depois de olhar para o quadro, e escrever no texto a hora a que o escrevemos.
2. Fazer o planeamento e a reunião diária no primeiro dia da sprint, mesmo que sejam só 30 minutos. O Dário marca-os até ao fim do dia anterior.
3. Começar a sprint pelas issues de que as outras dependem, e escolher menos issues quando perdemos dias.
4. Quem revê um PR que mexe no schema.sql corre o ficheiro duas vezes numa base de dados que já tem dados.
5. O Noélio grava e envia a demonstração ao coordenador de turno no penúltimo dia da sprint, para o retorno chegar a tempo.

## Uso da IA na Sprint 5

- Dário, 18/12: Usei o Claude para ver no repositório o que o Paulo registou no sprint-4.md e no processo.md, e para escrever a lista de correcções do fecho da Sprint 4. Li o texto e confirmei no GitHub as horas dos PRs.

- Dário, 19/12: Usei o Claude para me explicar o que o Scrum Guide diz sobre impedimentos e como os contornar, para ver o que o processo.md diz sobre quem faz o quê e para escrever o rascunho do planeamento da Sprint 5, que depois ajustei às issues do quadro. Li o planeamento e comparei-o com o requisitos.md, com o README e com o quadro.

- Noélio, 19/12: Usei o Claude para escrever a primeira versão dos textos das issues novas da Sprint 5, com a descrição, os critérios de aceitação e as dependências de cada uma. Assim que apareceu que a Página das medidas precisa de uma lista de ocorrências, que ainda não existe. Li revi e editei cada texto dos critérios, como Product Owner.

- Paulo, 19/12: Usei o Claude nas correcções do fecho da Sprint 4 (#55) e para preparar o sprint-5.md a partir do planeamento que o Noélio mandou. Li o ficheiro e comparei-o com as instruções do Noélio.

- Dário, 20/12: Usei a claude para rever texto apenas.

- Noélio, 20/12: não fiz o uso de IA durante a realização das tarefas 

- Paulo, 20/12: Usei o Claude para escrever a ligação das páginas de entrar, turmas e alunos à API real (#56) e para me guiar a criar a base de dados no meu computador. O Claude compilou o servidor do main com uma base de dados falsa e correu as páginas num navegador. Eu corri o servidor com o meu MySQL e o /api/saude deu ok.

- Dário, 21/12: Usei o Claude para me ajudar com alguns comandos do Git e do MySQL, para me dar ideias de como fazer  e tbm fazer algumas partes do código do #20 (os dois modelos, o AlunoDao, o OcorrenciaDao, o HistoricoController e a linha no Main), com a ideia primeiro , e para me dar testes automáticos.

- Noélio, 21/12: Usei o Claude para me guiar no #19: a tabela medida, com a chave estrangeira para o par da ocorrencia_aluno, o modelo, o DAO e o controlador das medidas, o texto do README. Eu criei os ficheiros, compilei, corri o servidor, testei o POST e o PUT com o curl e vi a linha na tabela medida. Li o código e corrigi o schema.sql depois da revisão do Dário

- Paulo, 21/12: Usei o Claude para escrever a página das ocorrências (#57), para me guiar a arrancar o servidor, para escrever as linhas de hoje do registo e para aplicar ao sprint-5.md o texto de fecho que o Dário mandou. Eu corri o servidor com o meu MySQL, registei uma ocorrência com vários alunos e confirmei as linhas na base de dados.