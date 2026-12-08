package br.verificasenha.core;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/** Funções de hash. SHA-1 é usado aqui apenas por compatibilidade com o
 *  protocolo público do Have I Been Pwned — nunca use SHA-1 para proteger
 *  senhas armazenadas (para isso, use PBKDF2, bcrypt ou Argon2). */
public final class HashUtil {

    private HashUtil() { }

    public static String sha1Hex(String texto) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-1");
            byte[] hash = md.digest(texto.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().withUpperCase().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-1 indisponível nesta JVM", e);
        }
    }
}
