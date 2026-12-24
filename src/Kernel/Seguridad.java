package Kernel;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Utilidades para almacenar contrasenas de forma segura (SHA-256 con sal).
 * Formato guardado: "sha256$&lt;sal&gt;$&lt;hash&gt;".
 * Las contrasenas antiguas en texto plano se siguen aceptando y se
 * convierten al nuevo formato la primera vez que el usuario inicia sesion.
 */
public final class Seguridad {

    private static final String PREFIJO = "sha256$";
    private static final SecureRandom RANDOM = new SecureRandom();

    private Seguridad() {
    }

    public static String hashPassword(String password) {
        if (password == null || password.isEmpty()) {
            return "";
        }
        byte[] sal = new byte[16];
        RANDOM.nextBytes(sal);
        String salTexto = Base64.getEncoder().encodeToString(sal);
        return PREFIJO + salTexto + "$" + digest(salTexto, password);
    }

    public static boolean verificar(String password, String almacenado) {
        if (password == null || almacenado == null || almacenado.isEmpty()) {
            return false;
        }
        if (!esHash(almacenado)) {
            return MessageDigest.isEqual(
                    almacenado.getBytes(StandardCharsets.UTF_8),
                    password.getBytes(StandardCharsets.UTF_8));
        }
        String[] partes = almacenado.split("\\$");
        if (partes.length != 3) {
            return false;
        }
        String esperado = digest(partes[1], password);
        return MessageDigest.isEqual(
                esperado.getBytes(StandardCharsets.UTF_8),
                partes[2].getBytes(StandardCharsets.UTF_8));
    }

    public static boolean esHash(String almacenado) {
        return almacenado != null && almacenado.startsWith(PREFIJO);
    }

    private static String digest(String sal, String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(sal.getBytes(StandardCharsets.UTF_8));
            byte[] hash = md.digest(password.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no disponible", e);
        }
    }
}
