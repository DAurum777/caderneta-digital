# Modelo de dados

Este documento descreve as tabelas da base de dados caderneta, em MySQL 8. O ficheiro database/schema.sql cria as doze tabelas: utilizador, turma, aluno, encarregado, aluno_encarregado, ocorrencia, ocorrencia_aluno, pessoa_ocorrencia, medida, contacto, sessao e tentativa.

## Os cinco módulos e as tabelas

| Módulo | Tabelas | Estado |
|---|---|---|
| Entrar com palavra-passe e perfil | utilizador, sessao, tentativa | Criadas |
| Turmas e alunos | turma, aluno | Criadas |
| Ocorrências com vários alunos | ocorrencia, ocorrencia_aluno | Criadas |
| Medidas | medida | Criada |
| Histórico do aluno | Sem tabela própria | Consulta sobre as outras tabelas |

## Tabelas criadas

### utilizador

Guarda quem entra na aplicação.

| Campo | Tipo | Chave | Descrição |
|---|---|---|---|
| id | INT | Chave primária | Número automático |
| nome_utilizador | VARCHAR(50) | Único | Nome que a pessoa escreve para entrar |
| nome | VARCHAR(100) | | Nome completo |
| palavra_passe_hash | VARCHAR(100) | | Hash da palavra-passe, no formato sal:hash |
| perfil | ENUM | | Administrador, Coordenador de turno ou Direcção |

Nós nunca guardamos a palavra-passe. Guardamos o hash, que o ficheiro util/Hash.java gera com PBKDF2WithHmacSHA256, um sal aleatório de 16 bytes, 600000 repetições e uma chave de 256 bits. O sal e o hash ficam em Base64, separados por dois pontos. O texto tem sempre 69 caracteres, por isso 100 chega.

### turma

Guarda as turmas. Os campos cobrem o requisito RF02, turnos, cursos, classes e turmas.

| Campo | Tipo | Chave | Descrição |
|---|---|---|---|
| id | INT | Chave primária | Número automático |
| nome | VARCHAR(50) | | Nome da turma, por exemplo 10A |
| turno | ENUM | | Manhã, Tarde ou Noite |
| curso | VARCHAR(100) | | Nome do curso |
| classe | VARCHAR(20) | | Classe da turma, por exemplo 10.ª |

### aluno

Guarda os alunos. Só guardamos os dados mínimos. Não há morada nem telefone.

| Campo | Tipo | Chave | Descrição |
|---|---|---|---|
| id | INT | Chave primária | Número automático |
| numero_processo | VARCHAR(20) | Único | Número de processo do aluno |
| nome | VARCHAR(100) | | Nome completo |
| turma_id | INT | Chave estrangeira para turma(id) | Turma do aluno |

### encarregado

| Campo | Tipo | Regra | O que guarda |
| --- | --- | --- | --- |
| id | INT | Chave primária | Número do encarregado |
| nome | VARCHAR(100) | | Nome |
| contacto | VARCHAR(20) | | Telefone |

### aluno_encarregado

Liga cada aluno aos seus encarregados.

| Campo | Tipo | Regra | O que guarda |
| --- | --- | --- | --- |
| aluno_id | INT | Chave primária com encarregado_id, estrangeira para aluno(id) | Aluno |
| encarregado_id | INT | Chave primária com aluno_id, estrangeira para encarregado(id) | Encarregado |

Cada aluno tem no máximo dois encarregados. Um encarregado tem um ou mais alunos.

### ocorrencia

Guarda cada ocorrência que o coordenador regista. O protótipo pede o dia e a hora, por isso a tabela tem os dois campos.

| Campo | Tipo | Chave | Descrição |
|---|---|---|---|
| id | INT | Chave primária | Número automático |
| data | DATE | | Dia da ocorrência |
| hora | TIME | | Hora da ocorrência |
| descricao | TEXT | | O que aconteceu |
| coordenador_id | INT | Chave estrangeira para utilizador(id) | Coordenador que registou. O servidor tira-o da sessão |

### ocorrencia_aluno

Liga as ocorrências aos alunos. Uma ocorrência tem vários alunos, e um aluno tem várias ocorrências.

| Campo | Tipo | Chave | Descrição |
|---|---|---|---|
| ocorrencia_id | INT | Chave estrangeira para ocorrencia(id) | Ocorrência |
| aluno_id | INT | Chave estrangeira para aluno(id) | Aluno que esteve na ocorrência |

A chave primária junta os dois campos. Assim, o mesmo aluno não entra duas vezes na mesma ocorrência.


### pessoa_ocorrencia

Guarda as testemunhas e os intervenientes de uma ocorrência.

| Campo | Tipo | Regra | O que guarda |
| --- | --- | --- | --- |
| id | INT | Chave primária | Número da linha |
| ocorrencia_id | INT | Chave estrangeira para ocorrencia(id) | Ocorrência |
| nome | VARCHAR(100) | | Nome da pessoa |
| funcao | ENUM | Aluno, Professor ou Funcionário | Função da pessoa |
| tipo | ENUM | Testemunha ou Interveniente | O que a pessoa fez na ocorrência |

### contacto

Guarda cada contacto com um encarregado, por causa de um aluno numa ocorrência.

| Campo | Tipo | Regra | O que guarda |
| --- | --- | --- | --- |
| id | INT | Chave primária | Número do contacto |
| ocorrencia_id | INT | Chave estrangeira, junto com aluno_id, para ocorrencia_aluno | Ocorrência |
| aluno_id | INT | Chave estrangeira, junto com ocorrencia_id, para ocorrencia_aluno | Aluno |
| encarregado_id | INT | Chave estrangeira para encarregado(id) | Quem foi contactado |
| data | DATE | | Dia do contacto |
| modo | ENUM | Telefone, Mensagem ou Reunião | Como foi |
| resumo | TEXT | | O que se disse |

### medida

Guarda as medidas que o coordenador aplica a uma ocorrência.

| Campo | Tipo | Chave | Descrição |
|---|---|---|---|
| id | INT | Chave primária | Número automático |
| ocorrencia_id | INT | Chave estrangeira, junto com aluno_id, para ocorrencia_aluno | Ocorrência a que a medida responde |
| aluno_id | INT | Chave estrangeira, junto com ocorrencia_id, para ocorrencia_aluno | Aluno a quem a medida se aplica |
| descricao | TEXT | | Medida aplicada |
| estado | ENUM | | Pendente ou Cumprida. Começa como Pendente |
| data | DATE | | Dia da medida |

Uma medida responde a um aluno numa ocorrência. A chave estrangeira junta os dois campos. Por isso o MySQL só aceita um aluno que esteve nessa ocorrência.

Uma medida começa como Pendente. O coordenador marca-a como Cumprida quando o aluno a cumpre. Se se enganar, volta a marcá-la como Pendente.

### sessao

Guarda quem tem a sessão aberta. Quando a pessoa entra, o servidor cria uma linha e põe o código da sessão num cookie do navegador. O cookie é HttpOnly, por isso o JavaScript da página não o lê.

| Campo | Tipo | Chave | Descrição |
|---|---|---|---|
| codigo | CHAR(43) | Chave primária | Código da sessão. O servidor gera 32 bytes aleatórios e escreve-os em Base64. A comparação distingue maiúsculas de minúsculas |
| utilizador_id | INT | Chave estrangeira para utilizador(id) | Quem entrou |
| ultimo_uso | DATETIME | | Momento do último pedido da pessoa |

Cada pedido com sessão põe o ultimo_uso na hora actual. Depois de 30 minutos sem uso, a sessão deixa de valer e a pessoa entra outra vez. Quando a pessoa carrega em Sair, o servidor apaga a linha.

### tentativa

Conta as entradas falhadas de cada nome de utilizador. Serve para travar quem tenta adivinhar uma palavra-passe.

| Campo | Tipo | Chave | Descrição |
|---|---|---|---|
| nome_utilizador | VARCHAR(50) | Chave primária | Nome que a pessoa escreveu na entrada. Não tem chave estrangeira, porque o nome escrito nem sempre existe |
| falhas | INT | | Entradas falhadas seguidas. Começa em 0 |
| bloqueado_ate | DATETIME | | Até quando o nome fica bloqueado. Fica vazio enquanto não há bloqueio |

À quinta falha, o servidor bloqueia o nome durante 5 minutos e põe as falhas a zero. Com o nome bloqueado, o servidor nem confere a palavra-passe e responde 429. Uma entrada certa apaga a linha.

## Histórico do aluno

O histórico não tem tabela própria. É uma consulta que junta, para um aluno, as ocorrências e as medidas. Usa as tabelas ocorrencia_aluno, ocorrencia e medida.

## Ligações entre as tabelas

| Ligação | Como se liga |
|---|---|
| Uma turma tem muitos alunos | aluno.turma_id aponta para turma.id |
| Um coordenador regista muitas ocorrências | ocorrencia.coordenador_id aponta para utilizador.id |
| Uma ocorrência tem vários alunos e um aluno tem várias ocorrências | A tabela ocorrencia_aluno liga as duas |
| Uma ocorrência tem várias medidas ou nenhuma, cada uma para um aluno dessa ocorrência | O par medida.ocorrencia_id e medida.aluno_id aponta para o par da tabela ocorrencia_aluno |
| Um utilizador tem várias sessões | sessao.utilizador_id aponta para utilizador.id |
| As entradas falhadas guardam-se pelo nome que a pessoa escreveu | tentativa.nome_utilizador não aponta para nenhuma tabela, porque o nome escrito nem sempre existe |

## Dados de teste

O ficheiro database/seed.sql enche as tabelas utilizador, turma e aluno com dados fictícios. Tem 3 utilizadores, um por perfil, 3 turmas e 10 alunos. As outras cinco tabelas começam vazias e a aplicação enche-as. O schema.sql apaga as tabelas e cria-as de novo, por isso apaga também os dados. Corremos primeiro o schema.sql e depois o seed.sql.

Só corremos o schema.sql na primeira vez ou quando queremos recomeçar do zero, porque ele apaga os dados que a aplicação guardou.

### Contas de teste

Os três utilizadores do seed.sql usam palavras-passe fictícias, só para testes.

| Nome de utilizador | Perfil | Palavra-passe |
|---|---|---|
| administrador | Administrador | PALAVRA1 |
| coordenador | Coordenador de turno | PALAVRA2 |
| direccao | Direcção | PALAVRA3 |

### Como geramos os hashes

Compilamos o util/Hash.java e corremos o método main com as palavras-passe que queremos. Cada linha que o programa escreve é o hash da palavra que está na mesma posição.

```
javac -encoding UTF-8 -d out src/ao/isptec/caderneta/util/Hash.java
java -cp out ao.isptec.caderneta.util.Hash PALAVRA1 PALAVRA2 PALAVRA3
```

O sal é aleatório. Por isso, o hash da mesma palavra-passe sai diferente em cada execução. Todos servem.

### Como conferir uma palavra-passe e um hash

Antes de o login existir, abrimos o jshell na pasta do projecto e chamamos o método conferir. Ele devolve true se a palavra-passe corresponde ao hash.

```
jshell --class-path out
ao.isptec.caderneta.util.Hash.conferir("PALAVRA1", "hash copiado do seed.sql")
```
