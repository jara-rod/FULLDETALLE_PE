
package utilidades;

import java.security.SecureRandom;
import java.security.MessageDigest;
import java.security.GeneralSecurityException;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class PasswordUtil {

    private static final int ITERACIONES = 600000;
    private static final int LONGITUD_HASH = 256;
    private static final int LONGITUD_SALT = 16;

    private static final SecureRandom RANDOM =
            new SecureRandom();

    private PasswordUtil() {
    }

    // Generar hash de una contraseña

    public static String generarHash(String password) {

        byte[] salt = new byte[LONGITUD_SALT];

        RANDOM.nextBytes(salt);

        byte[] hash = calcularHash(
                password, salt, ITERACIONES);

        return ITERACIONES + "$"
                + Base64.getEncoder().encodeToString(salt)
                + "$"
                + Base64.getEncoder().encodeToString(hash);
    }

    // Verificar una contraseña ingresada

    public static boolean verificarPassword(
            String password, String hashGuardado) {

        if (password == null || hashGuardado == null) {
            return false;
        }

        try {

            String[] partes = hashGuardado.split("\\$");

            if (partes.length != 3) {
                return false;
            }

            int iteraciones = Integer.parseInt(partes[0]);

            if (iteraciones < 600000 ||
                    iteraciones > 2000000) {
                return false;
            }

            byte[] salt =
                    Base64.getDecoder().decode(partes[1]);

            byte[] hashOriginal =
                    Base64.getDecoder().decode(partes[2]);

            if (salt.length != LONGITUD_SALT ||
                    hashOriginal.length != LONGITUD_HASH / 8) {
                return false;
            }

            byte[] hashCalculado = calcularHash(
                    password, salt, iteraciones);

            return MessageDigest.isEqual(
                    hashOriginal, hashCalculado);

        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    // Algoritmo interno PBKDF2

    private static byte[] calcularHash(
            String password,
            byte[] salt,
            int iteraciones) {

        PBEKeySpec spec = new PBEKeySpec(
                password.toCharArray(),
                salt,
                iteraciones,
                LONGITUD_HASH);

        try {

            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance(
                            "PBKDF2WithHmacSHA256");

            return factory.generateSecret(spec)
                    .getEncoded();

        } catch (GeneralSecurityException e) {

            throw new IllegalStateException(
                    "Error al procesar la contraseña", e);

        } finally {

            spec.clearPassword();
        }
    }
}
