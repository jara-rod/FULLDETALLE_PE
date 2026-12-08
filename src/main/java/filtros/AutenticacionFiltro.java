
package filtros;

import java.io.IOException;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebFilter("/*")
public class AutenticacionFiltro implements Filter {

    @Override
    public void doFilter(
            ServletRequest request,
            ServletResponse response,
            FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req =
                (HttpServletRequest) request;

        HttpServletResponse resp =
                (HttpServletResponse) response;

        String contexto = req.getContextPath();

        String ruta = req.getRequestURI()
                .substring(contexto.length());

        HttpSession sesion = req.getSession(false);

        boolean autenticado = sesion != null
                && sesion.getAttribute("idUsuario") != null;

        // Recursos de acceso publico

        boolean recursoPublico =
                ruta.equals("/")
                || ruta.equals("/index.jsp")
                || ruta.equals("/login")
                || ruta.startsWith("/assets/");

        // Evitar acceso sin autenticacion

        if (!autenticado && !recursoPublico) {

            resp.sendRedirect(contexto + "/");

            return;
        }

        // Evitar volver al login con sesion activa

        if (autenticado
                && (ruta.equals("/")
                || ruta.equals("/index.jsp"))) {

            resp.sendRedirect(contexto + "/dashboard");

            return;
        }

        // Evitar almacenamiento de paginas privadas

        if (!recursoPublico) {

            resp.setHeader(
                    "Cache-Control",
                    "no-cache, no-store, must-revalidate");

            resp.setHeader("Pragma", "no-cache");

            resp.setDateHeader("Expires", 0);
        }

        chain.doFilter(request, response);
    }
}
