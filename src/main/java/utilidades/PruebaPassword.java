
package utilidades;

public class PruebaPassword {

    public static void main(String[] args) {

        String password = "ClaveDePrueba123!";

        String hash = PasswordUtil.generarHash(password);

        String segundoHash =
                PasswordUtil.generarHash(password);

        System.out.println("==============================");
        System.out.println("FULLDETALLE.PE - SEGURIDAD");
        System.out.println("==============================");

        System.out.println("Hash generado:");
        System.out.println(hash);

        System.out.println("Longitud: " + hash.length());

        System.out.println("Contraseña correcta: "
                + PasswordUtil.verificarPassword(
                        password, hash));

        System.out.println("Contraseña incorrecta: "
                + PasswordUtil.verificarPassword(
                        "claveincorrecta", hash));

        System.out.println("Hash diferente por salt: "
                + !hash.equals(segundoHash));

        System.out.println("==============================");
    }
}
