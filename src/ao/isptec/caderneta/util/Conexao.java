package ao.isptec.caderneta.util;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

// Abre ligações à base de dados MySQL com os dados do ficheiro config.properties
public class Conexao {

    private static final String FICHEIRO = "config.properties";
    private static Properties config;

    // Lê o ficheiro uma só vez. O servidor tem de arrancar na pasta principal do projecto
    private static synchronized Properties lerConfig() throws SQLException {
        if (config == null) {
            Properties lidas = new Properties();
            try (FileInputStream entrada = new FileInputStream(FICHEIRO)) {
                lidas.load(entrada);
            } catch (IOException e) {
                throw new SQLException("Não encontrei o ficheiro do config.properties na pasta principal. "
                        + "Copia o config.exemplo.properties para config.properties e escreve a tua palavra-passe.", e);
            }
            config = lidas;
        }
        return config;
    }

    // Abre uma ligação nova. Quem a pede fecha-a no fim, com try-with-resources
    public static Connection abrir() throws SQLException {
        Properties dados = lerConfig();
        return DriverManager.getConnection(
                dados.getProperty("url"),
                dados.getProperty("utilizador"),
                dados.getProperty("palavraPasse"));
    }
}