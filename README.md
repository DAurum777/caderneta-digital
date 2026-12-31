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

Este relatório regista os testes do #58. O Paulo Gaspar correu os 34 casos a 30/12/2026, no navegador, com o servidor e o MySQL reais do computador dele. Os dados são os do `seed.sql`, todos fictícios. Os casos correm com `SIMULAR = false`, que é o valor de `frontend/js/api.js` no main, por isso falam com o servidor e o MySQL reais. A aplicação publicada online não faz parte destes testes.

Resultado: 34 casos passaram e 0 falharam, em 34 casos. O caso 1 só passou depois de uma correcção, descrita em Falhas e correcções.

### Como correr os casos

1. Começa pelo caso 1, num clone novo, só com os passos da secção Documentação técnica. Isto deixa a base de dados limpa, com o `seed.sql`.
2. Corre os outros casos por rondas, porque os últimos usam dados criados pelos primeiros. A ordem é esta: os casos sem entrar (5 a 9), depois o Administrador (2, 11, 12, 13, 20, 25, 32), depois o Coordenador de turno (3, 14, 16, 17, 18, 21, 22, 23, 26, 27, 28, 10) e no fim a Direcção (4, 15, 19, 24, 29, 30, 31, 33, 34).
3. No caso 7, usa um utilizador inventado. Com uma conta verdadeira, ficas 5 minutos sem a poder usar.
4. Os casos 16 e 30 usam a consola do navegador (F12, separador Consola). No Chrome, escreve primeiro `allow pasting` e carrega em Enter. Depois cola o comando. O resultado aparece como `403`.

Caso 16, com a sessão do Coordenador de turno:

```
fetch('/api/turmas', {method: 'POST', headers: {'Content-Type': 'application/json'}, body: JSON.stringify({nome: 'X1', turno: 'Manhã', curso: 'Teste', classe: '1.ª'})}).then(r => r.status)
```

Caso 30, com a sessão da Direcção:

```
fetch('/api/medidas', {method: 'POST', headers: {'Content-Type': 'application/json'}, body: JSON.stringify({ocorrenciaId: 1, alunoId: 1, descricao: 'Teste de acesso'})}).then(r => r.status)
```

### Casos de teste

| Nº | Módulo | Perfil | Passos | Resultado esperado | Resultado obtido | Data | Testou |
|---|---|---|---|---|---|---|---|
| 1 | Entrar | Nenhum | Num clone novo, segue só os passos deste README: base de dados, config.properties, compilar e executar. Abre http://localhost:8080 e /api/saude. | Aparece o ecrã de entrar. O /api/saude mostra "baseDeDados":"ok". | Passou | 30/12/2026 | Paulo |
| 2 | Entrar | Administrador | Entra com a conta administrador. | Abre a página Turmas. O menu mostra o nome e o perfil Administrador. | Passou | 30/12/2026 | Paulo |
| 3 | Entrar | Coordenador de turno | Entra com a conta coordenador. | Abre a página Turmas. O menu mostra o nome e o perfil Coordenador de turno. | Passou | 30/12/2026 | Paulo |
| 4 | Entrar | Direcção | Entra com a conta direccao. | Abre a página Turmas. O menu mostra o nome e o perfil Direcção. | Passou | 30/12/2026 | Paulo |
| 5 | Entrar | Nenhum | Escreve o utilizador coordenador e uma palavra-passe errada. Carrega em Entrar. | Aparece a mensagem de utilizador ou palavra-passe errados. Ficas no ecrã de entrar. | Passou | 30/12/2026 | Paulo |
| 6 | Entrar | Nenhum | Deixa os dois campos vazios e carrega em Entrar. | Aparece "Escreve o utilizador e a palavra-passe." | Passou | 30/12/2026 | Paulo |
| 7 | Entrar | Nenhum | Falha 5 vezes a entrada com o utilizador inventado teste-bloqueio. Tenta uma sexta vez. | Depois das 5 falhas, a tentativa seguinte mostra "Falhaste 5 vezes. Espera 5 min e tenta outra vez." | Passou | 30/12/2026 | Paulo |
| 8 | Entrar | Nenhum | Sem entrar, abre http://localhost:8080/turmas.html. | A página volta ao ecrã de entrar. | Passou | 30/12/2026 | Paulo |
| 9 | Entrar | Nenhum | Sem entrar, abre http://localhost:8080/api/historico?aluno=1. | O servidor responde 401 com a mensagem "Ainda não entraste...". | Passou | 30/12/2026 | Paulo |
| 10 | Entrar | Coordenador de turno | Carrega em Sair. Depois abre http://localhost:8080/turmas.html. | Voltas ao ecrã de entrar nos dois passos. | Passou | 30/12/2026 | Paulo |
| 11 | Turmas e alunos | Administrador | Em Criar turma, escreve nome 13D, turno Noite, curso Informática e classe 13.ª. Carrega em Criar turma. | Aparece "Turma criada." e a 13D entra na tabela. | Passou | 30/12/2026 | Paulo |
| 12 | Turmas e alunos | Administrador | Na linha da 13D, carrega em Editar. Muda o curso para Contabilidade e carrega em Guardar alterações. | Aparece "Turma guardada." e a tabela mostra o curso novo. | Passou | 30/12/2026 | Paulo |
| 13 | Turmas e alunos | Administrador | Tenta criar uma turma sem escrever o curso. | Aparece a mensagem de que todos os campos são obrigatórios. O campo do curso fica marcado. | Passou | 30/12/2026 | Paulo |
| 14 | Turmas e alunos | Coordenador de turno | Abre Turmas. | Vês as turmas. Não vês o formulário Criar turma nem a coluna Editar. Aparece a nota do perfil. | Passou | 30/12/2026 | Paulo |
| 15 | Turmas e alunos | Direcção | Abre Turmas. | Vês as turmas. Não vês o formulário Criar turma nem a coluna Editar. Aparece a nota do perfil. | Passou | 30/12/2026 | Paulo |
| 16 | Turmas e alunos | Coordenador de turno | Na consola do navegador, envia um POST para /api/turmas (comando mais abaixo). | O servidor responde 403. | Passou | 30/12/2026 | Paulo |
| 17 | Turmas e alunos | Coordenador de turno | Em Alunos, escolhe a 10A no filtro. Em Registar aluno, escreve o nome Mariana Teixeira e o número de processo 2026011, com a turma 10A. Carrega em Registar aluno. | Aparece "Aluno registado." e a Mariana entra na tabela da 10A. | Passou | 30/12/2026 | Paulo |
| 18 | Turmas e alunos | Coordenador de turno | Regista outro aluno com o mesmo número de processo, 2026011. | Aparece a mensagem de que já existe um aluno com esse número. Nada fica registado. | Passou | 30/12/2026 | Paulo |
| 19 | Turmas e alunos | Direcção | Abre Alunos e escolhe a turma 10A. | Vês a lista de alunos, com a Mariana do caso 17. Não vês o formulário Registar aluno. Aparece a nota do perfil. | Passou | 30/12/2026 | Paulo |
| 20 | Turmas e alunos | Administrador | Abre Alunos e escolhe a turma 10A. | Vês a lista de alunos. Não vês o formulário Registar aluno. Aparece a nota do perfil. | Passou | 30/12/2026 | Paulo |
| 21 | Ocorrências | Coordenador de turno | Em Ocorrências, escolhe a 10A. Marca Beatriz Fernandes e Carlos Domingos. Em "O que aconteceu", escreve Discussão na sala durante a aula de Matemática. Carrega em Registar ocorrência. | Aparece "Ocorrência registada com 2 alunos." | Passou | 30/12/2026 | Paulo |
| 22 | Ocorrências | Coordenador de turno | Marca um aluno e escreve só Atraso em "O que aconteceu". Carrega em Registar ocorrência. | Aparece a mensagem dos 10 a 2000 caracteres. Nada fica registado. | Passou | 30/12/2026 | Paulo |
| 23 | Ocorrências | Coordenador de turno | Marca um aluno, escreve uma descrição com mais de 10 caracteres e muda a data para amanhã. Carrega em Registar ocorrência. | Aparece a mensagem de que a data e a hora ficam no futuro. Nada fica registado. | Passou | 30/12/2026 | Paulo |
| 24 | Ocorrências | Direcção | Abre Ocorrências. | Não vês o formulário. Aparece só a nota do perfil. | Passou | 30/12/2026 | Paulo |
| 25 | Ocorrências | Administrador | Abre Ocorrências. | Não vês o formulário. Aparece só a nota do perfil. | Passou | 30/12/2026 | Paulo |
| 26 | Medidas | Coordenador de turno | Em Medidas, escolhe a 10A e a Beatriz Fernandes. Na ocorrência do caso 21, escreve em Nova medida: Pedir desculpa à turma. Marca Carlos Domingos em "Incluir também". Carrega em Registar medida. | Aparece "Medida registada para 2 alunos." A medida da Beatriz fica Pendente. | Passou | 30/12/2026 | Paulo |
| 27 | Medidas | Coordenador de turno | Na medida da Beatriz, carrega em Marcar como cumprida. | O estado passa a Cumprida. O botão passa a Marcar como pendente. | Passou | 30/12/2026 | Paulo |
| 28 | Medidas | Coordenador de turno | Escreve só Ok em Nova medida e carrega em Registar medida. | Aparece a mensagem dos 5 caracteres. Nada fica registado. | Passou | 30/12/2026 | Paulo |
| 29 | Medidas | Direcção | Abre Medidas e escolhe a 10A e a Beatriz Fernandes. | Vês as medidas e o estado. Não vês o formulário nem os botões. Aparece a nota do perfil. | Passou | 30/12/2026 | Paulo |
| 30 | Medidas | Direcção | Na consola do navegador, envia um POST para /api/medidas (comando mais abaixo). | O servidor responde 403. | Passou | 30/12/2026 | Paulo |
| 31 | Histórico | Direcção | Abre Histórico. Escolhe a 10A e a Beatriz Fernandes. | Aparece a ocorrência da Beatriz, com a medida e o estado Cumprida. | Passou | 30/12/2026 | Paulo |
| 32 | Histórico | Administrador | Abre Histórico. Escolhe a turma 11B e o aluno Fátima Gomes. | Aparece "Este aluno não tem ocorrências registadas." | Passou | 30/12/2026 | Paulo |
| 33 | Histórico | Direcção | No histórico da Beatriz, procura o formulário Registar contacto. | O formulário não aparece. | Passou | 30/12/2026 | Paulo |
| 34 | Histórico | Direcção | Abre http://localhost:8080/api/historico?aluno=9999. | O servidor responde 404 com a mensagem "Este aluno não existe...". | Passou | 30/12/2026 | Paulo |

### Notas dos testes

A versão testada é o main de 30/12/2026. O caso 1 deu problemas à primeira, na configuração. O ficheiro `config.exemplo.properties` tinha o url da base de dados partido em duas linhas, e o Java trata a segunda linha como outra propriedade, por isso o url fica cortado. A correcção está neste PR: o url ficou numa só linha e o caso passou. A procura de alunos por nome (#112) não faz parte destes 34 casos.

### Falhas e correcções

| Caso | O que aconteceu | Issue ou correcção |
|---|---|---|
| 1 | O arranque deu problemas na configuração. O `config.exemplo.properties` tinha o url partido em duas linhas. | Corrigido neste PR. O url ficou numa só linha. |

### Captura de ecrã

![Histórico da Beatriz Fernandes, com a ocorrência, a medida e o estado Cumprida](docs/testes/historico-beatriz.png)

A captura mostra o resultado do caso 31. A ocorrência é de 30/12/2026 e os nomes são fictícios. Os textos da ocorrência (Gritou com o professor) e da medida (Limpeza na escola) são diferentes dos da tabela, mas o resultado é o mesmo.
