# Requisitos da Caderneta Digital do Coordenador de Turno

### Actores e perfis de utilizador

| Perfil | Quem é | O que faz |
|--------|--------|-----------|
| Administrador | A pessoa da escola que gere a aplicação. | Gere utilizadores e permissões. Gere turnos, cursos, classes e turmas. |
| Coordenador de turno | O utilizador principal. | Regista e consulta alunos. Regista ocorrências e medidas. Consulta o histórico dos alunos. |
| Direcção | A direcção da escola, que pede resumos ao coordenador. | Só consulta. Vê o histórico e o resumo das ocorrências por turma. |

### Requisitos funcionais

Os RF01 a RF15 vêm dos pedidos do coordenador de turno. O RF16 vem do produto mínimo obrigatório. A secção O que a aplicação faz hoje, a seguir à tabela, diz o estado de cada um.

| ID | Requisito | Produto mínimo | Módulo |
|---|---|---|---|
| RF01 | Gerir utilizadores e permissões | Sim, em versão simples, com perfis fixos | Autenticação |
| RF02 | Gerir turnos, cursos, classes e turmas | Sim | Turmas e alunos |
| RF03 | Registar e consultar alunos | Sim | Turmas e alunos |
| RF04 | Registar e associar encarregados de educação | Não | Posterior |
| RF05 | Registar ocorrências escolares | Sim | Ocorrências |
| RF06 | Associar vários alunos a uma ocorrência | Sim | Ocorrências |
| RF07 | Descrever detalhadamente os acontecimentos | Sim | Ocorrências |
| RF08 | Registar testemunhas e intervenientes | Não | Posterior |
| RF09 | Registar medidas e decisões | Sim | Medidas |
| RF10 | Acompanhar o cumprimento das medidas | Sim | Medidas |
| RF11 | Registar contactos com encarregados | Não | Posterior |
| RF12 | Agendar reuniões | Não | Rejeitado |
| RF13 | Enviar notificações e lembretes | Não | Rejeitado |
| RF14 | Consultar o histórico individual dos alunos | Sim | Histórico |
| RF15 | Gerar relatórios e indicadores | Não | Posterior |
| RF16 | Autenticação por palavra-passe, com acesso por perfil | Sim | Autenticação |

### O que a aplicação faz hoje

Estado a 29/12/2026, depois do PR #101. Feito quer dizer que o requisito funciona no navegador. Por fazer quer dizer que a issue ainda não está no main. O manual do utilizador, no README, explica cada página.

| ID | Estado | O que a aplicação faz |
|---|---|---|
| RF01 | Feito em versão simples | Há três perfis fixos, que vêm do seed.sql. O servidor confere o perfil em cada pedido. Não há página para criar ou apagar utilizadores. |
| RF02 | Feito | O Administrador cria e edita turmas na página Turmas. O turno, o curso e a classe são campos da turma, por isso não há páginas separadas para os gerir. Os três perfis consultam as turmas. |
| RF03 | Feito em parte | O Coordenador de turno regista alunos na página Alunos, com nome, número de processo e turma. Os três perfis consultam os alunos de cada turma. O servidor já filtra os alunos por nome, mas a página ainda não tem esse campo. |
| RF04 | Por fazer | Issue #23. |
| RF05 | Feito | O Coordenador de turno regista ocorrências na página Ocorrências, com data e hora. A data e a hora não ficam no futuro. Depois de registada, a ocorrência não se edita nem se apaga. |
| RF06 | Feito | Uma ocorrência leva de 1 a 100 alunos, mesmo de turmas diferentes. |
| RF07 | Feito | O campo O que aconteceu guarda a descrição, com 10 a 2000 caracteres. |
| RF08 | Por fazer | Issue #21. |
| RF09 | Feito | O Coordenador de turno regista a medida na página Medidas, com 5 a 2000 caracteres. A medida liga-se a um aluno que esteve na ocorrência. Ao marcar vários alunos, cada um fica com a sua medida. |
| RF10 | Feito | A medida começa como Pendente. O Coordenador marca-a como Cumprida e, se se enganar, volta a marcá-la como Pendente. |
| RF11 | Por fazer | Issue #24. |
| RF12 | Rejeitado | Ver a secção Pedidos acrescentados ou rejeitados. |
| RF13 | Rejeitado | Ver a secção Pedidos acrescentados ou rejeitados. |
| RF14 | Feito | Na página Histórico, os três perfis escolhem a turma e o aluno. Aparecem as ocorrências dele, da mais recente para a mais antiga, com as medidas e o estado de cada uma. |
| RF15 | Por fazer | Issue #22, o resumo das ocorrências por turma. |
| RF16 | Feito | A pessoa entra com o nome de utilizador e a palavra-passe. O servidor guarda só o hash da palavra-passe. A sessão acaba ao fim de 30 minutos sem uso. Depois de 5 entradas falhadas com o mesmo nome, o nome fica bloqueado 5 minutos. Cada perfil só chega ao que lhe cabe. |

### Requisitos não funcionais

| ID | Tipo | Requisito |
|---|---|---|
| RNF01 | Usabilidade | A interface segue as dez heurísticas de Nielsen. |
| RNF02 | Usabilidade | Todos os campos dos formulários têm etiquetas claras. |
| RNF03 | Usabilidade | As mensagens de erro explicam como corrigir o problema. |
| RNF04 | Acessibilidade | Contraste suficiente entre o texto e o fundo (WCAG 2.2). |
| RNF05 | Acessibilidade | Texto alternativo nas imagens que transmitem informação. |
| RNF06 | Acessibilidade | Dá para usar a aplicação só com o teclado. |
| RNF07 | Compatibilidade | A interface adapta-se ao ecrã do computador e do telemóvel. |
| RNF08 | Segurança | Autenticação por palavra-passe. A palavra-passe não é guardada em texto. |
| RNF09 | Segurança | Cada perfil só vê e faz o que lhe é permitido. |
| RNF10 | Privacidade | Todos os dados de teste são fictícios (Lei n.º 22/11, de 17 de Junho). |
| RNF11 | Execução | A aplicação executa localmente a partir do código do repositório, seguindo o README. |

### Histórias de utilizador

Lista completa das issues: https://github.com/DAurum777/caderneta-digital/issues

| Ordem | Módulo | Issue | Sprint prevista |
|---|---|---|---|
| 1 | Autenticação por palavra-passe, com acesso por perfil | #16 | Sprint 4 |
| 2 | Gestão de turmas e alunos | #17 | Sprint 4 |
| 3 | Registo de ocorrências | #18 | Sprint 4 |
| 4 | Registo das medidas aplicadas | #19 | Sprint 5 |
| 5 | Consulta do histórico do aluno | #20 | Sprint 5 |

### Ordem da lista do produto e justificação

A ordem da lista do produto segue as dependências entre os módulos.

1. Autenticação por palavra-passe, com acesso por perfil. Vem primeiro, porque todos os módulos precisam de saber quem entrou e com que perfil.
2. Gestão de turmas e alunos. Vem a seguir, porque uma ocorrência precisa de alunos.
3. Registo de ocorrências. Vem antes das medidas, porque uma medida liga-se a uma ocorrência.
4. Registo das medidas aplicadas.
5. Consulta do histórico do aluno. Vem no fim dos cinco, porque reúne as ocorrências e as medidas.

Os módulos 1 a 3 ficam na Sprint 4 e os módulos 4 e 5 na Sprint 5. Depois dos cinco módulos vêm os quatro pedidos que ficam, na ordem da secção seguinte. Eles seguem os cenários do enunciado e as dependências. O RF11 vem depois do RF04, porque precisa do encarregado registado. Estes quatro pedidos só entram numa sprint se sobrar tempo depois dos cinco módulos.

### Pedidos acrescentados ou rejeitados

Pedidos que ficam, depois dos cinco módulos do produto mínimo, por esta ordem:

1. RF08, testemunhas e intervenientes (issue #21). O primeiro cenário do enunciado pede que o coordenador registe quem assistiu à discussão. Acrescenta-se ao módulo das ocorrências, que já existe.
2. RF15, relatórios e indicadores (issue #22). Reduzimos o pedido a um resumo das ocorrências por turma num período. É o que o terceiro cenário pede, e usa os dados que já temos.
3. RF04, encarregados de educação (issue #23). O segundo cenário pergunta se o encarregado foi contactado. Para o contactar, ele tem de estar registado.
4. RF11, contactos com encarregados (issue #24). Depende do RF04. Guarda a data, o modo e o resumo de cada contacto.

Pedidos que rejeitamos:

- RF12, agendar reuniões. Nenhum cenário o pede e nada depende dele. Com 6 sprints e 3 pessoas, preferimos acabar bem os módulos dos cenários. O RF11 já regista a data de cada reunião que aconteceu.
- RF13, notificações e lembretes. Enviar mensagens exige e-mail ou SMS, ou seja, um serviço fora da aplicação. A aplicação executa só no computador (RNF11) e usa só dados fictícios (RNF10), por isso não temos como as enviar.

### Diagrama de casos de uso

![Diagrama de casos de uso](casos-de-uso.png)
