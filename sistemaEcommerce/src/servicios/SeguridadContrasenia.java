package servicios;

import java.security.SecureRandom;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class SeguridadContrasenia {

    private static final int ITERACIONES = 600000;

    public static String generarHash(String contrasena) {

        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);

        byte[] hash = calcularHash(contrasena, salt);

        return Base64.getEncoder().encodeToString(salt) + ":" +
               Base64.getEncoder().encodeToString(hash);
    }

    public static boolean verificar(String contrasena, String hashGuardado) {

        String[] partes = hashGuardado.split(":");

        if (partes.length != 2) {
            return false;
        }

        byte[] salt = Base64.getDecoder().decode(partes[0]);
        byte[] hashOriginal = Base64.getDecoder().decode(partes[1]);
        byte[] hashCalculado = calcularHash(contrasena, salt);

        return MessageDigest.isEqual(hashOriginal, hashCalculado);
    }

    private static byte[] calcularHash(String contrasena, byte[] salt) {

        PBEKeySpec spec = new PBEKeySpec(
                contrasena.toCharArray(), salt, ITERACIONES, 256);

        try {

            return SecretKeyFactory
                    .getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec)
                    .getEncoded();

        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Error al proteger contraseña", e);
        } finally {
            spec.clearPassword();
        }
    }
}