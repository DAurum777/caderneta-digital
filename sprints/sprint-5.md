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

## 20/12/2026

Noélio: Fiz: Hoje não avancei nas issues da Sprint 5. Vou fazer: Decidir de manhã o que sai da sprint, porque só falta um dia. Começar o #19 a 21/12: decidir se a medida se liga ao aluno, escrever a tabela medida e abrir o PR como rascunho. Falar com o coordenador sobre a continuação do projecto. Rever os PRs do Paulo. Impedimentos: Não trabalhei no projecto hoje.

Dário: Fiz: Fiz a Limpeza do repositório (#63): pus o .DS_Store e o Thumbs.db no .gitignore e limpei a indentação e as linhas em branco do Main, do Utilizador e dos controllers de turmas e alunos. Enviei o ramo para o GitHub e abri o PR para o Paulo rever. Vou fazer: O #20, a começar pelo endereço que lista as ocorrências de um aluno, e abrir o PR como rascunho no mesmo dia. Rever os PRs do Noélio. Impedimentos: Só falta um dia para o fim da sprint e o #20 ainda não começou.

- Paulo: Fiz: Preparei a ligação das páginas de entrar, turmas e alunos à API real, no #56. Pus o SIMULAR em false e troquei os nomes dos campos para os do servidor: nomeUtilizador, palavraPasse, numeroProcesso e turmaId. Criei a base de dados caderneta no meu MySQL, com os dados de teste, e corri o servidor. O endereço /api/saude deu ok. Vou fazer: Abrir o PR do #56 com entrar, turmas e alunos, depois de testar as três contas no navegador. Acabar o #55, que falta mover a imagem do quadro da Sprint 4 e corrigir o link no sprint-4.md. Escrever a página das ocorrências (#57). Ligar as páginas das ocorrências, das medidas e do histórico à API real, quando o #19 e o #20 entrarem no main. Escrever o plano e o relatório de testes (#58). Fazer a captura do quadro e registar a revisão e a retrospectiva. Impedimentos: Perdi tempo a preparar o MySQL no meu computador. Ele escutava na porta 3305 e não tinha a base de dados do projecto. O config.exemplo.properties traz o url partido em duas linhas. A ligação das páginas das ocorrências, das medidas e do histórico depende do #19, do #20, do #57, do #59 e do #62, e nenhum está no main.

## Contribuições e revisões da Sprint 5

Plano de 19/12/2026. A 21/12 confirmamos o que cada um fez e corrigimos o que mudou.

- Noélio: Contribuição: código (o registo das medidas aplicadas, #19, e a página das medidas, #59) e documentação (o manual do utilizador, #60, e a demonstração da Sprint 4, #61). Revisão de código a um colega: os PRs do Paulo.
- Dário: Contribuição: código (o histórico do aluno, #20, a página do histórico, #62, e a limpeza do repositório, #63), a verificação do teclado e do telemóvel (#64) e documentação (a revisão, a retrospectiva e as medidas de fluxo). Revisão de código a um colega: os PRs do Noélio e os PRs do Paulo que registam as reuniões diárias.
- Paulo: Contribuição: código (a página das ocorrências, #57, e a ligação das páginas à API real, #56) e documentação (as correcções do fecho da Sprint 4, #55, o plano e o relatório de testes, #58, e o registo das reuniões diárias). Revisão de código a um colega: os PRs do Dário.

## Revisão da Sprint 5 (21/12/2026)

O que foi demonstrado: Por preencher.

Demonstração enviada ao coordenador de turno: Por preencher.

Retorno do coordenador de turno: Por preencher.

Quadro da Sprint 5: Por preencher.

## Medidas de fluxo da Sprint 5

| Sprint | Trabalho em curso (máximo) | Débito | Idade do mais antigo em curso | Tempo de ciclo de 3 issues |
|---|---|---|---|---|
| 5 | Por preencher | Por preencher | Por preencher | Por preencher |

Interpretação: Por preencher.

## Retrospectiva da Sprint 5 (21/12/2026)

O que correu bem: Por preencher.

O que correu mal: Por preencher.

Desafio a vigiar: Por preencher.

O que vamos mudar depois da Sprint 5: Por preencher.

## Uso da IA na Sprint 5

- Dário, 18/12: Usei o Claude para ver no repositório o que o Paulo registou no sprint-4.md e no processo.md, e para escrever a lista de correcções do fecho da Sprint 4. Li o texto e confirmei no GitHub as horas dos PRs.

- Dário, 19/12: Usei o Claude para me explicar o que o Scrum Guide diz sobre impedimentos e como os contornar, para ver o que o processo.md diz sobre quem faz o quê e para escrever o rascunho do planeamento da Sprint 5, que depois ajustei às issues do quadro. Li o planeamento e comparei-o com o requisitos.md, com o README e com o quadro.

- Noélio, 19/12: Usei o Claude para escrever a primeira versão dos textos das issues novas da Sprint 5, com a descrição, os critérios de aceitação e as dependências de cada uma. Assim que apareceu que a Página das medidas precisa de uma lista de ocorrências, que ainda não existe. Li revi e editei cada texto dos critérios, como Product Owner.

- Paulo, 19/12: Usei o Claude nas correcções do fecho da Sprint 4 (#55) e para preparar o sprint-5.md a partir do planeamento que o Noélio mandou. Li o ficheiro e comparei-o com as instruções do Noélio.

-Dário, 20/12: Usei a claude para rever texto apenas.

-Noélio,20/12: não fiz o uso de IA durante a realização das tarefas 

-Paulo, 20/12: Usei o Claude para escrever a ligação das páginas de entrar, turmas e alunos à API real (#56) e para me guiar a criar a base de dados no meu computador. O Claude compilou o servidor do main com uma base de dados falsa e correu as páginas num navegador. Eu corri o servidor com o meu MySQL e o /api/saude deu ok.