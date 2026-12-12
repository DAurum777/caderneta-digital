# \# Caderneta Digital do Coordenador de Turno

# 

# Projecto do Lab #02 de Engenharia de Software I, ISPTEC, 2026/2027.

# Aplicação web para o coordenador de turno gerir turmas, alunos, ocorrências, medidas e o histórico de cada aluno.

# 

# Turma: M1

# Grupo: GX

# Docente: Judson Paiva

# 

# \## Membros

# 

# | Nome | Número | GitHub | Responsabilidade |

# |---|---|---|---|

# | Noélio Bastos | 20240413 | @ASTR0K1 | Product Owner e Developer |

# | Dário Baptista | 20240234 | @DAurum777 | Scrum Master e Developer |

# | Paulo Gaspar | 20240592 | @paulogaspar12 | Developer |

# 

# \## Links

# 

# \- Quadro Kanban: https://github.com/users/DAurum777/projects/1/views/1

# \- Processo do grupo: \[processo.md](processo.md)

# \- Registo das sprints: \[sprints](sprints/)

# \- Aplicação publicada: ainda não existe

# 

## Documentação técnica

Requisito: Java 17 ou superior, com o `javac` instalado (JDK). Para confirmar, corre `java -version` e `javac -version`.

Compilar e executar, a partir da pasta principal do projecto:

Windows (PowerShell):

mkdir out -Force
javac -encoding UTF-8 -d out src\ao\isptec\caderneta\Main.java src\ao\isptec\caderneta\controller\SaudeController.java src\ao\isptec\caderneta\util\Estaticos.java
java -cp out ao.isptec.caderneta.Main


Linux ou macOS:

mkdir -p out
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out ao.isptec.caderneta.Main


Depois abre `http://localhost:8080` no navegador. Deve aparecer a frase «A aplicação está a funcionar (servidor: ok).». Para parar o servidor, carrega em Ctrl+C.

Pastas:

- `src`: código Java do servidor e da API (endereços que começam por `/api`).
- `frontend`: HTML, CSS e JavaScript dos ecrãs. O servidor Java entrega estes ficheiros.

O servidor tem de arrancar na pasta principal do projecto, porque procura a pasta `frontend` a partir dela.

# Por fazer.

# 

# \## Manual do utilizador

# 

# Por fazer.

# 

# \## Relatório de testes

# 

# Por fazer.

