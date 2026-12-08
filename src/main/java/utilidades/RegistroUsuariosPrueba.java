
package utilidades;

import java.util.Scanner;
import java.sql.SQLException;

import dao.DAOFactory;
import entidades.Rol;
import entidades.Usuario;
import interfaces.UsuarioDAO;

public class RegistroUsuariosPrueba {

    public static void main(String[] args) {

        DAOFactory fabrica =
                DAOFactory.getDAOFactory(DAOFactory.MYSQL);

        UsuarioDAO usuarioDAO = fabrica.getUsuarioDAO();

        try (Scanner teclado = new Scanner(System.in)) {

            System.out.println("==============================");
            System.out.println("FULLDETALLE.PE");
            System.out.println("REGISTRO DE USUARIOS");
            System.out.println("==============================");

            registrar(usuarioDAO, teclado,
                    1, 1, "ADMINISTRADOR",
                    "admin@example.test");

            registrar(usuarioDAO, teclado,
                    2, 2, "VENDEDOR",
                    "ventas@example.test");

            System.out.println("==============================");
            System.out.println("Proceso finalizado.");
            System.out.println("==============================");

        } catch (SQLException e) {

            System.out.println("Error en la base de datos.");
            e.printStackTrace();

        }
    }

    private static void registrar(
            UsuarioDAO usuarioDAO,
            Scanner teclado,
            int idEmpleado,
            int idRol,
            String nombreRol,
            String correo) throws SQLException {

        System.out.println();
        System.out.println("Rol: " + nombreRol);
        System.out.println("Correo: " + correo);

        if (usuarioDAO.buscarPorCorreo(correo) != null) {

            System.out.println("El usuario ya existe.");
            return;

        }

        String password;

        do {

            System.out.print("Ingrese una contraseña de prueba: ");
            password = teclado.nextLine();

            if (password.length() < 12) {

                System.out.println(
                        "Debe tener al menos 12 caracteres.");
            }

        } while (password.length() < 12);

        Usuario usuario = new Usuario();

        usuario.setIdEmpleado(idEmpleado);

        usuario.setRol(new Rol(idRol, nombreRol));

        usuario.setPasswordHash(
                PasswordUtil.generarHash(password));

        usuario.setEstadoUsuario("A");

        boolean registrado =
                usuarioDAO.registrarUsuario(usuario);

        if (registrado) {

            System.out.println("Usuario registrado correctamente.");

        } else {

            System.out.println("No se pudo registrar el usuario.");

        }
    }
}
