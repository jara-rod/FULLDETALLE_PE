
package servlet;

import java.io.IOException;
import java.sql.SQLException;

import dao.DAOFactory;
import entidades.Dashboard;
import interfaces.DashboardDAO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        // Verificar sesion activa

        HttpSession sesion = request.getSession(false);

        if (sesion == null
                || sesion.getAttribute("idUsuario") == null) {

            response.sendRedirect(
                request.getContextPath() + "/");

            return;

        }

        // Evitar almacenamiento de paginas privadas

        response.setHeader(
            "Cache-Control",
            "no-cache, no-store, must-revalidate");

        response.setHeader("Pragma", "no-cache");

        response.setDateHeader("Expires", 0);

        // Identificar el perfil autenticado

        String rol =
                (String) sesion.getAttribute("rol");

        boolean administrador =
                "ADMINISTRADOR".equals(rol);

        boolean vendedor =
                "VENDEDOR".equals(rol);

        // Verificar perfiles autorizados

        if (!administrador && !vendedor) {

            response.sendError(
                HttpServletResponse.SC_FORBIDDEN,
                "No tiene permisos para acceder al sistema.");

            return;

        }

        try {

            // Obtener la fabrica DAO

            DAOFactory fabrica =
                    DAOFactory.getDAOFactory(
                        DAOFactory.MYSQL);

            DashboardDAO dashboardDAO =
                    fabrica.getDashboardDAO();

            // Consultar informacion segun el perfil

            Dashboard dashboard =
                    dashboardDAO.obtenerResumen(
                        administrador);

            // Enviar informacion a la vista JSP

            request.setAttribute(
                "dashboard", dashboard);

            request.setAttribute(
                "tituloPagina", "Panel principal");

            request.setAttribute(
                "moduloActivo", "dashboard");

            // Mostrar dashboard

            request.getRequestDispatcher(
                "/WEB-INF/vistas/dashboard/dashboard.jsp")
                .forward(request, response);

        } catch (SQLException e) {

            log("Error al consultar el dashboard", e);

            response.sendError(
                HttpServletResponse.SC_SERVICE_UNAVAILABLE,
                "No se pudo consultar la informacion del dashboard.");

        }

    }

}
