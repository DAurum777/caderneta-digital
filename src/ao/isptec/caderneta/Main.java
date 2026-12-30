package ao.isptec.caderneta;

import ao.isptec.caderneta.controller.MedidasController;
import ao.isptec.caderneta.controller.ResumoController;
import ao.isptec.caderneta.controller.EncarregadosController;
import ao.isptec.caderneta.controller.ContactosController;
import ao.isptec.caderneta.controller.AlunosController;
import ao.isptec.caderneta.controller.HistoricoController;
import ao.isptec.caderneta.controller.OcorrenciasController;
import ao.isptec.caderneta.controller.SaudeController;
import ao.isptec.caderneta.controller.TurmasController;
import ao.isptec.caderneta.util.Estaticos;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import ao.isptec.caderneta.controller.EntrarController;

/**
 * Ponto de entrada do backend.
 * Usa só o servidor HTTP que já vem no JDK (com.sun.net.httpserver).
 * O backend faz duas coisas:
 *   1. responde aos pedidos da API, que começam por /api e devolvem JSON;
 *   2. entrega os ficheiros do frontend (HTML, CSS, JavaScript) da pasta frontend.
 */
public class Main {

    private static final int PORTA = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));

    public static void main(String[] args) throws IOException {
        HttpServer servidor = HttpServer.create(new InetSocketAddress(PORTA), 0);

        // API. O servidor escolhe sempre o endereço mais específico.
        // Entrar, saber quem entrou e sair
        EntrarController entrar = new EntrarController();
        servidor.createContext("/api/entrar", entrar);
        servidor.createContext("/api/eu", entrar);
        servidor.createContext("/api/sair", entrar);

        servidor.createContext("/api/ocorrencias", new OcorrenciasController());
        servidor.createContext("/api/saude", new SaudeController());
        servidor.createContext("/api/turmas", new TurmasController());
        servidor.createContext("/api/alunos", new AlunosController());
        servidor.createContext("/api/historico", new HistoricoController());
        servidor.createContext("/api/medidas", new MedidasController());
        servidor.createContext("/api/resumo", new ResumoController());
        servidor.createContext("/api/encarregados", new EncarregadosController());
        servidor.createContext("/api/contactos", new ContactosController());

        // Frontend: qualquer outro endereço vai buscar um ficheiro à pasta frontend.
        servidor.createContext("/", new Estaticos("frontend"));

        servidor.start();
        System.out.println("Caderneta Digital a correr em http://localhost:" + PORTA);
        System.out.println("Para parar: Ctrl+C");
    }
}
