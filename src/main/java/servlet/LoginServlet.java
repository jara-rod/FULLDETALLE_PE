
package servlet;

import java.io.IOException;
import java.sql.SQLException;

import dao.DAOFactory;
import entidades.Usuario;
import interfaces.UsuarioDAO;
import utilidades.PasswordUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        response.sendRedirect(
                request.getContextPath() + "/");
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String correo = request.getParameter("usuario");
        String clave = request.getParameter("clave");

        // Validar campos obligatorios

        if (correo == null || correo.isBlank()
                || clave == null || clave.isBlank()
                || correo.length() > 120
                || clave.length() > 256) {

            mostrarError(request, response,
                    "Ingrese un correo y contraseña validos.");

            return;
        }

        correo = correo.trim();

        try {

            DAOFactory fabrica =
                    DAOFactory.getDAOFactory(DAOFactory.MYSQL);

            UsuarioDAO usuarioDAO =
                    fabrica.getUsuarioDAO();

            Usuario usuario =
                    usuarioDAO.buscarPorCorreo(correo);

            // Validar credenciales

            if (usuario == null
                    || !usuario.isActivo()
                    || !PasswordUtil.verificarPassword(
                            clave, usuario.getPasswordHash())) {

                mostrarError(request, response,
                        "Correo o contraseña incorrectos.");

                return;
            }

            String rol = usuario.getRol().getNombreRol();

            if (!"ADMINISTRADOR".equals(rol)
                    && !"VENDEDOR".equals(rol)) {

                mostrarError(request, response,
                        "El usuario no tiene un rol autorizado.");

                return;
            }

            // Actualizar fecha de ultimo acceso

            usuarioDAO.actualizarUltimoAcceso(
                    usuario.getIdUsuario());

            // Eliminar sesion anterior

            HttpSession sesionAnterior =
                    request.getSession(false);

            if (sesionAnterior != null) {
                sesionAnterior.invalidate();
            }

            // Crear nueva sesion

            HttpSession sesion = request.getSession(true);

            sesion.setAttribute("idUsuario",
                    usuario.getIdUsuario());

            sesion.setAttribute("idEmpleado",
                    usuario.getIdEmpleado());

            sesion.setAttribute("nombreCompleto",
                    usuario.getNombreCompleto());

            sesion.setAttribute("correo",
                    usuario.getCorreo());

            sesion.setAttribute("rol", rol);

            // Tiempo de sesion: 30 minutos

            sesion.setMaxInactiveInterval(30 * 60);

            // Redireccion al dashboard

            response.sendRedirect(
                    request.getContextPath() + "/dashboard");

        } catch (SQLException e) {

            log("Error durante la autenticacion", e);

            mostrarError(request, response,
                    "No se pudo conectar con el sistema.");
        }
    }

    private void mostrarError(
            HttpServletRequest request,
            HttpServletResponse response,
            String mensaje)
            throws ServletException, IOException {

        request.setAttribute("error", mensaje);

        request.getRequestDispatcher("/index.jsp")
                .forward(request, response);
    }
}
