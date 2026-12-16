package ao.isptec.caderneta.util;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

// Gera e confere hashes de palavras-passe
public class Hash {

    private static final int TAMANHO_SAL = 16;     // bytes do sal
    private static final int ITERACOES = 600000;   // repeticoes da conta
    private static final int TAMANHO_CHAVE = 256;  // bits do hash

    // Calcula o hash de uma palavra-passe com um sal dado
    private static byte[] calcular(String palavraPasse, byte[] sal) throws Exception {
        PBEKeySpec especificacao = new PBEKeySpec(palavraPasse.toCharArray(), sal, ITERACOES, TAMANHO_CHAVE);
        SecretKeyFactory fabrica = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        return fabrica.generateSecret(especificacao).getEncoded();
    }

    // Gera o texto sal:hash que fica guardado na base de dados
    public static String gerar(String palavraPasse) throws Exception {
        byte[] sal = new byte[TAMANHO_SAL];
        new SecureRandom().nextBytes(sal);
        byte[] hash = calcular(palavraPasse, sal);
        Base64.Encoder codificador = Base64.getEncoder();
        return codificador.encodeToString(sal) + ":" + codificador.encodeToString(hash);
    }

    // Confere se a palavra-passe escrita corresponde ao texto sal:hash guardado
    public static boolean conferir(String palavraPasse, String guardado) throws Exception {
        String[] partes = guardado.split(":");
        if (partes.length != 2) {
            return false;
        }
        Base64.Decoder descodificador = Base64.getDecoder();
        byte[] sal = descodificador.decode(partes[0]);
        byte[] hashGuardado = descodificador.decode(partes[1]);
        byte[] hashNovo = calcular(palavraPasse, sal);
        return MessageDigest.isEqual(hashGuardado, hashNovo);
    }

    // Serve so para gerar os hashes do seed.sql
    public static void main(String[] args) throws Exception {
        for (String palavraPasse : args) {
            System.out.println(gerar(palavraPasse));
        }
    }
}