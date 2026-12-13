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
