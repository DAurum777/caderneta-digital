package ao.isptec.caderneta.model;


public class Utilizador {

    private final int id;
    private final String nomeUtilizador;
    private final String nome;
    private final String palavraPasseHash;
    private final String perfil;

    public Utilizador(int id, String nomeUtilizador, String nome, String palavraPasseHash, String perfil) {
        this.id = id;
        this.nomeUtilizador = nomeUtilizador;
        this.nome = nome;
        this.palavraPasseHash = palavraPasseHash;
        this.perfil = perfil;
    }

    public int getId() { return id; }
    public String getNomeUtilizador() { return nomeUtilizador; }
    public String getNome() { return nome; }
    public String getPalavraPasseHash() { return palavraPasseHash; }
    public String getPerfil() { return perfil; }
}