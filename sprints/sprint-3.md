# Sprint 3 (10 a 13 de Dezembro de 2026)

Nota: começamos o trabalho desta sprint só a 12/12/2026, o dia 3 de 4. Não registámos o planeamento nem a reunião diária a 10 e 11/12. O planeamento e a reunião diária abaixo são de 12/12/2026 e foram registados no repositório a 13/12/2026.

## Planeamento (12/12/2026)

Objectivo da Sprint: ter a lista do produto completa, os requisitos escritos e o esqueleto da aplicação a funcionar localmente.

Issues escolhidas:

- #11 Requisitos, actores, perfis e histórias de utilizador (Noélio)
- #12 Esqueleto da aplicação e README com instruções (Dário)
- #13 Actividades 1 a 8 no processo.md (Paulo)
- #14 Registo do planeamento e da reunião diária da Sprint 3 (Paulo)

Alteração a 12/12/2026, às 14h30: decidimos completar o processo.md nesta sprint e fazer as Actividades 3 a 8 pela ordem do enunciado. O Paulo escreve o processo.md todo, e os colegas leem e revêem cada parte. O Objectivo da Sprint não muda. O que não ficar pronto na Sprint 3 volta à lista do produto na revisão.

## Decisões tomadas (12/12/2026)

Tecnologia:

| Camada | Escolha | Razão |
|---|---|---|
| Backend | Java puro, com o servidor HTTP do JDK. A API devolve JSON em endereços que começam por `/api`. | Sabemos Java e conseguimos explicar todo o código. Sem framework. |
| Frontend | HTML, CSS e JavaScript puro. O servidor Java entrega os ficheiros da pasta `frontend`. | Um só comando para executar. Funciona sem internet na defesa. |
| Base de dados | MySQL, ligada por JDBC, com `database/schema.sql` e `database/seed.sql` (dados fictícios). | É relacional e já conhecemos o SQL. |
| Bibliotecas | Driver do MySQL e Gson, na pasta `lib/`, a partir da Sprint 4. | O JDK não traz nenhum dos dois. |
| Node.js | Não usamos. | Obrigava a instalar pacotes com internet e a correr dois servidores. |
| Segurança | PBKDF2 do JDK para as palavras-passe. Sessões por cookie com código aleatório. | Já vem no JDK. |

Perfis de utilizador: Administrador (cria utilizadores e gere turmas), Coordenador de turno (regista alunos, ocorrências e medidas) e Direcção (só consulta e vê relatórios).

Revisões de código desta sprint: o Noélio revê o #12 do Dário e os PRs #13 e #14 do Paulo. O Paulo revê o #11 do Noélio.

## Reuniões diárias

### 12/12/2026

- Noélio: Fiz: nada desde o fecho da Sprint 2. Vou fazer: criar as histórias de utilizador dos 5 módulos do produto mínimo e escrever o docs/requisitos.md com os actores, os perfis e os requisitos. Impedimentos: Nenhum
- Dário: Fiz: nada desde o fecho da Sprint 2. Vou fazer: o esqueleto da aplicação e o README com as instruções para executar localmente. Impedimentos: Nenhum
- Paulo: Fiz: nada desde o fecho da Sprint 2. Vou fazer: registar o planeamento e esta reunião, e escrever as Actividades 1 a 8 no processo.md. Impedimentos: estive offline e ocupado com tarefas de casa enquanto os colegas avançavam, o que me deixou ligeiramente desactualizado sobre o estado do trabalho.


## Revisão da Sprint 3 (13/12/2026)

Hoje revimos o que fizemos na Sprint 3 e falámos do trabalho de cada um. Os três estivemos presentes. Não definimos hoje os novos objectivos. Fazemos isso amanhã, na Planning da Sprint 4.

Concluímos as quatro issues da sprint. Nenhuma voltou à lista do produto.

- #11 Requisitos, actores, perfis e histórias de utilizador (PR #25)
- #12 Esqueleto da aplicação e README com instruções (PR #15)
- #13 Actividades 1 a 8 no processo.md (PR #27)
- #14 Registo do planeamento e da reunião diária da Sprint 3 (PR #26)

O diagrama de casos de uso entrou no main com um commit directo, sem ramo, PR nem revisão. Isso não cumpre a Definição de Pronto e fica aqui escrito.

Retorno do coordenador de turno: Noélio representou o coordenador.

Quadro da Sprint 3:

![Quadro da Sprint 3](../docs/quadros/sprint-3.png)

## Medidas de fluxo da Sprint 3

| Sprint | Trabalho em curso (máximo) | Débito | Idade do mais antigo em curso | Tempo de ciclo de 3 issues |
|---|---|---|---|---|
| 3 | 4 | 4 | Nenhum item em curso no fim da sprint | #11: 2 dias, #12: 2 dias, #13: 2 dias |

Abrimos as quatro issues no dia 12 e fechámo-las no dia 13. O trabalho em curso chegou a 4 cartões, contando o que esperava revisão. O débito foi 4, e cada issue demorou 2 dias. Os números mostram que começámos tudo no mesmo dia e deixámos a revisão e o registo para o último dia. Na Sprint 4 vamos rever os pedidos abertos antes de abrir um cartão novo e olhar para o mais antigo em cada reunião diária.

## Retrospectiva da Sprint 3 (13/12/2026)

O que correu bem: concluímos as quatro issues e todas fecharam com um PR.

O que correu mal: só começámos o trabalho a 9/12. O PR do #12 foi juntado às 00h07 de 13/12 e o do #14 às 22h56 de 13/12. O diagrama entrou com um commit directo no main.

Desafio a vigiar: o limite de 3 cartões em Em Curso cumpriu-se. Nunca tivemos mais de 3 cartões em Em Curso ao mesmo tempo. O limite vale só para a coluna Em Curso. Na medida do trabalho em curso contámos também os cartões em Em revisão, porque o trabalho só acaba em Concluído. Por isso a medida deu 4.

O que vamos mudar na Sprint 4:
1. Exigir um pull request para entrar no main, nas definições do repositório.
2. Rever os pedidos abertos antes de abrir um cartão novo.
3. Abrir os PRs mais cedo, para registar cada evento no próprio dia.

O PR da reunião diária de 12/12/2026 foi juntado a 13/12/2026.

A revisão e a retrospectiva fizeram-se a 13/12/2026. Registámo-las a 14/12/2026, depois da meia-noite. A hora do registo é a do merge deste PR no GitHub.

## Uso da IA na Sprint 3

12/12: o Claude orientou o Dário com o código do esqueleto e com a forma de incorporar as tecnologias escolhidas.
13/12: o Claude serviu para rever e organizar texto, para orientar os passos do Git, do GitHub e das medidas de fluxo, e para escrever o rascunho do requisitos.md e do diagrama.