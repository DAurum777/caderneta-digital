package ao.isptec.caderneta.controller;

import ao.isptec.caderneta.dao.OcorrenciaDao;
import ao.isptec.caderneta.model.Ocorrencia;
import ao.isptec.caderneta.model.Pessoa;
import ao.isptec.caderneta.model.Utilizador;
import ao.isptec.caderneta.util.Json;
import ao.isptec.caderneta.util.Sessao;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * POST /api/ocorrencias   regista uma ocorrência com um ou mais alunos (só o Coordenador de turno)
 * Corpo: {"data":"2026-12-15","hora":"10:30","descricao":"...", "alunoIds":[1,2],
 *         "pessoas":[{"nome":"...","funcao":"Professor","tipo":"Testemunha"}]}
 * A lista pessoas é opcional.
 */
public class OcorrenciasController implements HttpHandler {

    private static final List<String> FUNCOES = List.of("Aluno", "Professor", "Funcionário");
    private static final List<String> TIPOS = List.of("Testemunha", "Interveniente");

    private final OcorrenciaDao dao = new OcorrenciaDao();

    @Override
    public void handle(HttpExchange troca) throws IOException {
        try {
            if (!troca.getRequestURI().getPath().equals("/api/ocorrencias")) {
                Json.erro(troca, 404, "Endereço não encontrado. Usa /api/ocorrencias.");
            } else if (troca.getRequestMethod().equals("POST")) {
                criar(troca);
            } else {
                Json.erro(troca, 405, "Pedido não aceite. Usa POST em /api/ocorrencias.");
            }
        } catch (SQLException e) {
            System.out.println("Erro na base de dados: " + e.getMessage());
            Json.erro(troca, 500, "Não foi possível falar com a base de dados. Tenta outra vez.");
        } finally {
            troca.close();
        }
    }

    private void criar(HttpExchange troca) throws IOException, SQLException {
        // Só o Coordenador de turno regista. Se falhar, o Sessao já respondeu 401 ou 403
        Utilizador coordenador = Sessao.exigir(troca, "Coordenador de turno");
        if (coordenador == null) {
            return;
        }

        Ocorrencia pedido = Json.ler(troca, Ocorrencia.class);
        if (pedido == null) {
            Json.erro(troca, 400, "Não percebi os dados enviados. Envia um JSON com data, hora, descricao e alunoIds.");
            return;
        }

        LocalDate data = lerData(pedido.data());
        if (data == null) {
            Json.erro(troca, 400, "A data é obrigatória e tem de ter o formato ano-mês-dia. Exemplo: 2026-12-15.");
            return;
        }
        LocalTime hora = lerHora(pedido.hora());
        if (hora == null) {
            Json.erro(troca, 400, "A hora é obrigatória e tem de ter o formato horas:minutos. Exemplo: 10:30.");
            return;
        }
        if (LocalDateTime.of(data, hora).isAfter(LocalDateTime.now())) {
            Json.erro(troca, 400, "A data e a hora não podem estar no futuro. Escreve quando a ocorrência aconteceu.");
            return;
        }

        String descricao = pedido.descricao() == null ? "" : pedido.descricao().trim();
        if (descricao.length() < 10 || descricao.length() > 2000) {
            Json.erro(troca, 400, "A descrição é obrigatória. Escreve pelo menos uma frase, com 10 a 2000 caracteres.");
            return;
        }

        List<Integer> ids = pedido.alunoIds();
        if (ids == null || ids.isEmpty()) {
            Json.erro(troca, 400, "Escolhe pelo menos um aluno.");
            return;
        }
        if (ids.size() > 100 || ids.contains(null)) {
            Json.erro(troca, 400, "A lista de alunos está errada. Escolhe até 100 alunos da lista.");
            return;
        }
        // Se o mesmo aluno vier duas vezes, fica só uma
        List<Integer> alunos = ids.stream().distinct().toList();
        if (dao.contarAlunos(alunos) != alunos.size()) {
            Json.erro(troca, 400, "Há alunos que não existem. Escolhe só alunos da lista.");
            return;
        }

        List<Pessoa> pessoas = lerPessoas(pedido.pessoas());
        if (pessoas == null) {
            Json.erro(troca, 400, "Há uma testemunha ou um interveniente com dados errados. Escreve o nome (2 a 100 caracteres), a função e o tipo.");
            return;
        }

        Json.enviar(troca, 201, dao.criar(coordenador.getId(), data, hora, descricao, alunos, pessoas));
    }

    // Devolve a lista limpa (vazia se não vier nenhuma pessoa), ou null se alguma estiver errada
    private List<Pessoa> lerPessoas(List<Pessoa> pedidas) {
        List<Pessoa> limpas = new ArrayList<>();
        if (pedidas == null) {
            return limpas;
        }
        if (pedidas.size() > 50) {
            return null;
        }
        for (Pessoa p : pedidas) {
            // O null tem de ser visto antes do contains, porque List.of não aceita perguntas sobre null
            if (p == null || p.nome() == null || p.funcao() == null || p.tipo() == null) {
                return null;
            }
            String nome = p.nome().trim();
            if (nome.length() < 2 || nome.length() > 100 || !FUNCOES.contains(p.funcao()) || !TIPOS.contains(p.tipo())) {
                return null;
            }
            limpas.add(new Pessoa(nome, p.funcao(), p.tipo()));
        }
        return limpas;
    }

    // Devolve a data, ou null se o texto estiver vazio ou mal escrito
    private LocalDate lerData(String texto) {
        if (texto == null) {
            return null;
        }
        try {
            return LocalDate.parse(texto.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    // Devolve a hora, ou null se o texto estiver vazio ou mal escrito
    private LocalTime lerHora(String texto) {
        if (texto == null) {
            return null;
        }
        try {
            return LocalTime.parse(texto.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}