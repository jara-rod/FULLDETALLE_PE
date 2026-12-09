package filtros;

import dao.DAOFactory;
import interfaces.AdminUsuarioDAO;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;

@WebFilter("/*")
public class AutenticacionFiltro implements Filter {
	private final AdminUsuarioDAO dao = DAOFactory.getDAOFactory(DAOFactory.MYSQL).getAdminUsuarioDAO();
	private static final String HUELLA = "huellaAccesoV1";

	private boolean validar(HttpSession s) throws SQLException {
		if (s == null || s.getAttribute("idUsuario") == null)
			return false;
		int id;
		try {
			id = Integer.parseInt(s.getAttribute("idUsuario").toString());
		} catch (NumberFormatException e) {
			return false;
		}
		AdminUsuarioDAO.Acceso a = dao.acceso(id);
		if (a == null || !a.activo() || !a.rol().equals(s.getAttribute("rol")))
			return false;
		Object h = s.getAttribute(HUELLA);
		if (h != null && !a.huella().equals(h))
			return false;
		if (h == null)
			s.setAttribute(HUELLA, a.huella());
		return true;
	}

	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
			throws IOException, ServletException {
		HttpServletRequest q = (HttpServletRequest) request;
		HttpServletResponse r = (HttpServletResponse) response;
		String contexto = q.getContextPath(), ruta = q.getRequestURI().substring(contexto.length());
		if (ruta.startsWith("/assets/")) {
			chain.doFilter(request, response);
			return;
		}
		boolean inicio = ruta.equals("/") || ruta.equals("/index.jsp") || ruta.isEmpty(), login = ruta.equals("/login"),
				publico = inicio || login;
		r.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
		r.setHeader("Pragma", "no-cache");
		r.setDateHeader("Expires", 0);
		HttpSession s = q.getSession(false);
		boolean autenticado = false;
		try {
			if (s != null && s.getAttribute("idUsuario") != null) {
				autenticado = validar(s);
				if (!autenticado) {
					s.invalidate();
					s = null;
				}
			}
		} catch (SQLException e) {
			q.getServletContext().log("No se pudo verificar la cuenta", e);
			r.sendError(503, "No se pudo verificar su sesión. Intente nuevamente.");
			return;
		}
		if (!autenticado && !publico) {
			r.sendRedirect(contexto + "/");
			return;
		}
		if (autenticado && inicio) {
			r.sendRedirect(contexto + "/dashboard");
			return;
		}
		chain.doFilter(request, response);
		// El login existente crea la sesión; se vincula su huella sin modificar
		// LoginServlet.
		if (login && "POST".equals(q.getMethod())) {
			HttpSession nueva = q.getSession(false);
			try {
				if (nueva != null && nueva.getAttribute("idUsuario") != null && !validar(nueva))
					nueva.invalidate();
			} catch (SQLException e) {
				q.getServletContext().log("No se pudo vincular la sesión", e);
				if (nueva != null)
					nueva.invalidate();
			}
		}
	}
}