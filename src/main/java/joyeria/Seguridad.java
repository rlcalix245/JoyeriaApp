package joyeria;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/** Las contraseñas no se guardan en texto: se guarda su hash SHA-256 (igual que HASHBYTES en SQL Server). */
public class Seguridad {
    public static String hash(String texto) {
        try {
            byte[] b = MessageDigest.getInstance("SHA-256").digest(texto.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte x : b) sb.append(String.format("%02X", x));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }
}
