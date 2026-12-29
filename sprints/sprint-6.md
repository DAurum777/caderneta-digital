# Sprint 6 (27 a 30 de Dezembro de 2026)

Nota: o docente deu um novo período de trabalho, de 20/12/2026 a 10/01/2027, para melhorar, documentar e aplicar Scrum e Kanban. Decidimos fechar o projecto a 31/12. Só começamos a 27/12, por causa das festas de Natal e de outros trabalhos. A Sprint 6 dura 4 dias, como as anteriores.

## Planeamento (27/12/2026)

Objectivo da Sprint: ter os cinco módulos do produto mínimo a funcionar de ponta a ponta no navegador. O coordenador de turno regista uma ocorrência e uma medida e consulta o histórico do aluno. Depois acrescentamos as melhorias e documentamos tudo.

O coordenador de turno não respondeu ao vídeo que enviámos a 21/12 às 23h18. O Noélio continua a representá-lo. Voltamos a enviar um vídeo a 29/12.

Issues escolhidas:

- #20 Histórico do aluno: juntar as medidas de cada ocorrência. O PR #72 já trouxe as ocorrências (Dário)
- #56 Ligar as páginas à API real: as chamadas do histórico e das medidas no api.js, o menu e a limpeza da simulação (Paulo)
- #58 Plano e relatório de testes no README (Paulo)
- #59 Página das medidas (Noélio)
- #60 Manual do utilizador no README (Noélio)
- #62 Página do histórico do aluno (Dário)
- #64 Acessibilidade e telemóvel em todas as páginas (Dário)
- Correcções pequenas do código e dos ficheiros (Paulo)
- Acrescentar a Sprint 6 ao processo.md (Paulo)
- Editar turmas na página (Paulo)
- Filtrar alunos por nome na página (Paulo)
- Limitar as tentativas de entrada e expirar as sessões (Dário)
- #22 Resumo das ocorrências por turma (Dário)
- #21 Testemunhas e intervenientes (Noélio)
- Publicar a aplicação online (Noélio)
- #23 Encarregados de educação (Noélio)
- #24 Contactos com encarregados (Dário)
- Actualizar o modelo de dados e os requisitos (Paulo)
- Actualizar o relatório do Lab 02 com a Sprint 6 (Dário)
- Registo das reuniões diárias, uma issue por dia (Paulo)

Capacidade: somos três, com 3h a 4h por dia cada um, ou seja, de 36h a 48h nos 4 dias. Se o tempo não chegar, o Noélio decide o que sai da sprint. O que não ficar pronto volta ao backlog do produto. Primeiro fechamos o produto mínimo e a documentação. Os pedidos novos saem por esta ordem, do último para o primeiro: #24, #23, #21, #22, sessões, filtro e edição de turmas. A publicação online só sai em último caso.

Como vamos fazer:

| Issue | Quem | Revisor | Primeiro passo | Depende de | Fecha até |
|---|---|---|---|---|---|
| #20 Medidas no histórico | Dário | Paulo | Acrescentar as medidas à resposta do GET /api/historico | Nada | 27/12 |
| #56 Chamadas no api.js | Paulo | Noélio | Escrever as chamadas do histórico e das medidas | Nada | 27/12 |
| processo.md | Paulo | Dário | Mudar o parágrafo das datas das sprints | Nada | 27/12 |
| Correcções pequenas | Paulo | Noélio | Pôr o url do config.exemplo.properties numa só linha | Nada | 28/12 |
| #62 Página do histórico | Dário | Paulo | Mostrar as ocorrências e as medidas do aluno | #20 e #56 | 28/12 |
| #59 Página das medidas | Noélio | Dário | Registar uma medida e mudar o estado | #20 e #56 | 28/12 |
| #64 Acessibilidade e telemóvel | Dário | Paulo | Verificar as páginas com o teclado e no telemóvel | #59 e #62 | 29/12 |
| Editar turmas | Paulo | Noélio | Acrescentar o formulário de edição | Nada | 29/12 |
| Filtrar alunos | Paulo | Noélio | Acrescentar o campo do nome | Nada | 29/12 |
| Sessões e tentativas | Dário | Paulo | Contar as tentativas falhadas | Nada | 29/12 |
| #22 Resumo por turma | Dário | Paulo | Escrever a consulta das ocorrências por turma e período | Nada | 29/12 |
| #21 Testemunhas | Noélio | Dário | Acrescentar a tabela ao schema.sql | #59 | 29/12 |
| Publicação | Noélio | Dário | Criar a base de dados online e correr o schema.sql | Tudo o resto no main | 30/12 |
| #23 Encarregados | Noélio | Dário | Acrescentar a tabela e o registo | #21 | 30/12 |
| #24 Contactos | Dário | Paulo | Acrescentar a tabela e o registo | #23 | 30/12 |
| #60 Manual do utilizador | Noélio | Dário | Escrever os passos de cada perfil | #59 e #62 | 30/12 |
| #58 Testes | Paulo | Noélio | Listar os casos das páginas que já existem | As páginas novas | 30/12 |
| Modelo de dados e requisitos | Paulo | Noélio | Comparar com o schema.sql | As tabelas novas | 30/12 |
| Relatório do Lab 02 | Dário | Paulo | Escrever o capítulo da Sprint 6 | O fecho da sprint | 30/12 |

Revisões de código: o Dário revê os PRs do Noélio. O Noélio revê os PRs do Paulo. O Paulo revê os PRs do Dário. O Dário revê os PRs do registo das reuniões diárias, como Scrum Master.

Regras para esta sprint:

- Nenhum commit directo no main.
- Em Curso tem no máximo 3 cartões, e cada um tem uma issue em curso de cada vez.
- Cada PR abre-se como rascunho no dia em que o trabalho começa, e o colega revê no mesmo dia.
- Cada endereço novo da API chama o Sessao.exigir desde o primeiro commit, com o perfil certo.
- A Definição de Pronto é a do processo.md, com os oito pontos.
- Quem revê um PR que mexe no schema.sql corre o ficheiro duas vezes numa base de dados que já tem dados.
- Só o Paulo escreve nos ficheiros das sprints. O Noélio e o Dário mandam-lhe as linhas da reunião diária até às 22h.

A 29/12, o Noélio envia ao coordenador de turno um vídeo de 1 a 2 minutos.

Fecho da sprint, 30/12: o Noélio põe a tag sprint-6. O Dário escreve a revisão, a retrospectiva e as medidas de fluxo depois de olhar para o quadro e diz a hora a que as escreveu. O Paulo faz a captura do quadro e regista tudo.

## Reuniões diárias

### 27/12/2026

- Noélio: Fiz: Criei no GitHub as issues da Sprint 6 e passei para a Sprint 6 as issues que a Sprint 5 não concluiu. Vou fazer: O #59, a página das medidas, e o #60, o manual do utilizador. Rever o PR do Paulo com as correcções pequenas. Impedimentos: O #59 depende do #20 e do #56, que ainda não estão no main.
- Dário: Fiz: Preparei o planeamento da Sprint 6, de 27 a 30/12, com os textos das issues novas e o mapa dos ficheiros a mudar. Criei a Sprint 6 no quadro. Vou fazer: O #20, juntar as medidas ao histórico do aluno, e depois o #62. Rever os PRs do Noélio e os PRs do Paulo com o registo das reuniões diárias. Impedimentos: O #20 ainda não começou e o #59 e o #62 dependem dele.
- Paulo: Fiz: Escrevi o parágrafo das datas da Sprint 6 no processo.md e abri o PR #81. Preparei a proposta da Sprint 6 em PDF para o planeamento. Comecei as correcções pequenas do código e dos ficheiros (#82). Vou fazer: Acabar e testar as correcções pequenas e abrir o PR para o Noélio rever. Começar o #56, as chamadas do histórico e das medidas no api.js. Rever o PR do #20 do Dário quando o abrir. Impedimentos: O PR #81 teve conflitos com o main, no processo.md e no docs/quadros/Sprint4.png.

### 28/12/2026

- Noélio: Fiz: Revi o PR do Paulo. Não fiz as minhas issues por motivos pessoais. Vou fazer: Acabar as minhas issues, o #59, a página das medidas, e o #60, o manual do utilizador. Impedimentos: Nenhum.
- Dário: Fiz: Juntei as medidas ao histórico do aluno (#20) e criei a página do histórico (#62). Os dois já estão no main. Fiz o limite de tentativas de entrada e a expiração das sessões (#85) e abri o PR. Vou fazer: O #64, confirmar a acessibilidade e o uso no telemóvel. Rever os PRs do Noélio e do Paulo. Impedimentos: Nenhum. O PR do #85 já está no main.
- Paulo: Fiz: Acabei as correcções pequenas do código e dos ficheiros (#82). O PR já está no main. Fiz a edição de turmas na página (#84) e abri o PR #98. O Noélio reviu o PR e ele já está no main. Revi os PRs do Dário, o #20, o #62 e o das sessões (#85). Vou fazer: O #56, as chamadas das medidas no api.js. O filtro de alunos por nome na página. O plano de testes (#58). Impedimentos: O #58 depende da página das medidas (#59), que ainda não está no main.

### 29/12/2026

- Noélio: Fiz: Criei a página das medidas (#59) e escrevi o manual do utilizador (#60). Os dois já estão no main. Revi os PRs do Paulo (#56 e #87). Publiquei a aplicação online (#86). Vou fazer: Juntar o endereço da aplicação ao README e pôr a tag sprint-6. Impedimentos: Nenhum.
- Dário: Fiz: Juntei ao main os PRs do #59 e do #60 do Noélio. Verifiquei a acessibilidade e o telemóvel (#64), que já está no main. Fiz o resumo das ocorrências por turma (#22) e abri o PR. Vou fazer: O #24, contactos, se o #23 ficar pronto. No fecho, escrever a revisão, a retrospectiva e as medidas de fluxo. Impedimentos: Nenhum.
- Paulo: Fiz: Tirei a simulação das páginas e liguei-as à API real (#56). Actualizei o modelo de dados e os requisitos (#87). O Noélio reviu os dois PRs, o #102 e o #103. Os dois já estão no main. Testei as páginas no meu computador, com o servidor e a base de dados. Vou fazer: O plano e o relatório de testes (#58). O filtro de alunos por nome na página. Rever o PR do #24 do Dário quando o abrir. No fecho, a captura do quadro e o registo. Impedimentos: Nenhum. A página das medidas (#59) já está no main, por isso o #58 avança.

### 30/12/2026

- Noélio: Por preencher.
- Dário: Por preencher.
- Paulo: Por preencher.

## Contribuições e revisões da Sprint 6

Por preencher.

## Revisão da Sprint 6 (30/12/2026)

O que foi demonstrado: Por preencher.

Demonstração enviada ao coordenador de turno: Por preencher.

Retorno do coordenador de turno: Por preencher.

Quadro da Sprint 6: Por preencher.

## Medidas de fluxo da Sprint 6

| Sprint | Trabalho em curso (máximo) | Débito | Idade do mais antigo em curso | Tempo de ciclo de 3 issues |
|---|---|---|---|---|
| 6 | Por preencher | Por preencher | Por preencher | Por preencher |

Interpretação: Por preencher.

## Retrospectiva da Sprint 6 (30/12/2026)

O que correu bem: Por preencher.

O que correu mal: Por preencher.

Desafio a vigiar: Por preencher.

O que vamos mudar depois da Sprint 6: Por preencher.

## Uso da IA na Sprint 6

- Noélio, 27/12: Usei o Claude para escrever a primeira versão dos textos das issues novas da Sprint 6. Li e ajustei os critérios como Product Owner.
- Dário, 27/12: Usei o Claude para organizar o planeamento de hoje e decidir como íamos fazer os ajustes finais ao projecto, após terminar a primeira parte.
- Paulo, 27/12: Usei o Claude para rever o processo.md do PR #81 e para os comandos do Git que resolvem os conflitos desse PR, para preparar o PDF com a proposta da Sprint 6 e para encontrar o erro e escrever as correcções pequenas do código (#82).
- Noélio, 28/12: Não usei IA hoje.
- Dário, 28/12: Usei o Claude para propor o código, explicar a lógica e rever o código. No frontend havia coisas que eu não conhecia bem, por isso pedi explicações até as perceber e depois testei o código. Usei também para organizar textos, criar testes que mostram os pontos fracos, corrigir erros e comentar as explicações.
- Paulo, 28/12: Usei o Claude para escrever e testar a edição de turmas na página (#84), para os passos do Git e do PR, para ver de que depende o #58 e para escrever o registo da reunião diária.
- Noélio, 29/12: Usei o Claude para desenvolver o código do #59 e o texto do manual, e para me explicar a lógica.
- Dário, 29/12: Usei o Claude para fazer a verificação automática do #64 e para propor e rever código. Testei tudo no meu computador.
- Paulo, 29/12: Usei o Claude para escrever e testar o código do #56, que tira a simulação das páginas, e para me explicar o comum.js. Usei-o também para comparar o schema.sql e o código com os documentos e escrever os textos do #87, para os passos do Git e dos PRs e para escrever o registo da reunião diária. Testei o código no meu computador.
