\# Modelo de dados



Este documento descreve as tabelas da base de dados caderneta, em MySQL 8. As tabelas utilizador, turma e aluno existem desde a Sprint 4, no ficheiro database/schema.sql. As tabelas ocorrencia, ocorrencia\_aluno e medida ainda não existem. Aqui ficam como proposta, e confirmamos os tipos quando a issue de cada uma começar.



\## Os cinco módulos e as tabelas



| Módulo | Tabelas | Estado |

|---|---|---|

| Entrar com palavra-passe e perfil | utilizador | Criada |

| Turmas e alunos | turma, aluno | Criadas |

| Ocorrências com vários alunos | ocorrencia, ocorrencia\_aluno | Proposta |

| Medidas | medida | Proposta |

| Histórico do aluno | Sem tabela própria | Consulta sobre as outras tabelas |



\## Tabelas criadas



\### utilizador



Guarda quem entra na aplicação.



| Campo | Tipo | Chave | Descrição |

|---|---|---|---|

| id | INT | Chave primária | Número automático |

| nome\_utilizador | VARCHAR(50) | Único | Nome que a pessoa escreve para entrar |

| nome | VARCHAR(100) | | Nome completo |

| palavra\_passe\_hash | VARCHAR(100) | | Hash da palavra-passe, no formato sal:hash |

| perfil | ENUM | | Administrador, Coordenador de turno ou Direcção |



Nós nunca guardamos a palavra-passe. Guardamos o hash, que o ficheiro util/Hash.java gera com PBKDF2WithHmacSHA256, um sal aleatório de 16 bytes, 600000 repetições e uma chave de 256 bits. O sal e o hash ficam em Base64, separados por dois pontos. O texto tem sempre 69 caracteres, por isso 100 chega.



\### turma



Guarda as turmas. Os campos cobrem o requisito RF02, turnos, cursos, classes e turmas.



| Campo | Tipo | Chave | Descrição |

|---|---|---|---|

| id | INT | Chave primária | Número automático |

| nome | VARCHAR(50) | | Nome da turma, por exemplo 10A |

| turno | ENUM | | Manhã, Tarde ou Noite |

| curso | VARCHAR(100) | | Nome do curso |

| classe | VARCHAR(20) | | Classe da turma, por exemplo 10.ª |



\### aluno



Guarda os alunos. Só guardamos os dados mínimos. Não há morada nem telefone.



| Campo | Tipo | Chave | Descrição |

|---|---|---|---|

| id | INT | Chave primária | Número automático |

| numero\_processo | VARCHAR(20) | Único | Número de processo do aluno |

| nome | VARCHAR(100) | | Nome completo |

| turma\_id | INT | Chave estrangeira para turma(id) | Turma do aluno |



\## Tabelas propostas



Os tipos destas tabelas são uma proposta.



\### ocorrencia



Guarda cada ocorrência que o coordenador regista.



| Campo | Tipo | Chave | Descrição |

|---|---|---|---|

| id | INT | Chave primária | Número automático |

| data | DATE | | Dia da ocorrência |

| descricao | TEXT | | O que aconteceu |

| coordenador\_id | INT | Chave estrangeira para utilizador(id) | Coordenador que registou |



\### ocorrencia\_aluno



Liga as ocorrências aos alunos. Uma ocorrência tem vários alunos, e um aluno tem várias ocorrências.



| Campo | Tipo | Chave | Descrição |

|---|---|---|---|

| ocorrencia\_id | INT | Chave estrangeira para ocorrencia(id) | Ocorrência |

| aluno\_id | INT | Chave estrangeira para aluno(id) | Aluno que esteve na ocorrência |



A chave primária junta os dois campos. Assim, o mesmo aluno não entra duas vezes na mesma ocorrência.



\### medida



Guarda as medidas que o coordenador aplica a uma ocorrência.



| Campo | Tipo | Chave | Descrição |

|---|---|---|---|

| id | INT | Chave primária | Número automático |

| ocorrencia\_id | INT | Chave estrangeira para ocorrencia(id) | Ocorrência a que a medida responde |

| descricao | TEXT | | Medida aplicada |

| estado | ENUM | | Por preencher |

| data | DATE | | Dia da medida |



Os valores do campo estado estão por preencher.



\## Histórico do aluno



O histórico não tem tabela própria. É uma consulta que junta, para um aluno, as ocorrências e as medidas. Usa as tabelas ocorrencia\_aluno, ocorrencia e medida.



\## Ligações entre as tabelas



| Ligação | Como se liga |

|---|---|

| Uma turma tem muitos alunos | aluno.turma\_id aponta para turma.id |

| Um coordenador regista muitas ocorrências | ocorrencia.coordenador\_id aponta para utilizador.id |

| Uma ocorrência tem vários alunos e um aluno tem várias ocorrências | A tabela ocorrencia\_aluno liga as duas |

| Uma ocorrência tem várias medidas ou nenhuma | medida.ocorrencia\_id aponta para ocorrencia.id |



\## Dados de teste



O ficheiro database/seed.sql enche as tabelas utilizador, turma e aluno com dados fictícios. Tem 3 utilizadores, um por perfil, 3 turmas e 10 alunos. O schema.sql apaga as tabelas e cria-as de novo, por isso apaga também os dados. Corremos primeiro o schema.sql e depois o seed.sql.



\### Contas de teste



Os três utilizadores do seed.sql usam palavras-passe fictícias, só para testes.



| Nome de utilizador | Perfil | Palavra-passe |

|---|---|---|

| administrador | Administrador | PALAVRA1 |

| coordenador | Coordenador de turno | PALAVRA2 |

| direccao | Direcção | PALAVRA3 |



\### Como geramos os hashes



Compilamos o util/Hash.java e corremos o método main com as palavras-passe que queremos. Cada linha que o programa escreve é o hash da palavra que está na mesma posição.



```

javac -encoding UTF-8 -d out src/ao/isptec/caderneta/util/Hash.java

java -cp out ao.isptec.caderneta.util.Hash PALAVRA1 PALAVRA2 PALAVRA3

```



O sal é aleatório. Por isso, o hash da mesma palavra-passe sai diferente em cada execução. Todos servem.



\### Como conferir uma palavra-passe e um hash



Antes de o login existir, abrimos o jshell na pasta do projecto e chamamos o método conferir. Ele devolve true se a palavra-passe corresponde ao hash.



```

jshell --class-path out

ao.isptec.caderneta.util.Hash.conferir("PALAVRA1", "hash copiado do seed.sql")

```

