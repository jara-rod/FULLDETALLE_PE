package servlet;

import dao.DAOFactory;
import interfaces.AdminUsuarioDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.UUID;

@WebServlet("/cambiar-password")
public class CambiarPasswordServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private final AdminUsuarioDAO dao = DAOFactory.getDAOFactory(DAOFactory.MYSQL).getAdminUsuarioDAO();

	private boolean autorizado(HttpServletRequest q, HttpServletResponse r) throws IOException {
		HttpSession s = q.getSession(false);
		if (s == null || s.getAttribute("idUsuario") == null) {
			r.sendRedirect(q.getContextPath() + "/");
			return false;
		}
		return true;
	}

	private void mostrar(HttpServletRequest q, HttpServletResponse r) throws IOException, ServletException {
		HttpSession s = q.getSession(false);
		if (s.getAttribute("csrfClave") == null)
			s.setAttribute("csrfClave", UUID.randomUUID().toString());
		q.setAttribute("tituloPagina", "Mi contraseña");
		q.setAttribute("moduloActivo", "cambiar-password");
		q.getRequestDispatcher("/WEB-INF/vistas/usuarios/cambiar-password.jsp").forward(q, r);
	}

	@Override
	protected void doGet(HttpServletRequest q, HttpServletResponse r) throws IOException, ServletException {
		if (autorizado(q, r))
			mostrar(q, r);
	}

	@Override
	protected void doPost(HttpServletRequest q, HttpServletResponse r) throws IOException, ServletException {
		if (!autorizado(q, r))
			return;
		q.setCharacterEncoding("UTF-8");
		HttpSession s = q.getSession(false);
		Object token = s.getAttribute("csrfClave");
		if (token == null || !token.equals(q.getParameter("csrf"))) {
			r.sendError(403);
			return;
		}
		try {
			String nueva = q.getParameter("nueva");
			if (nueva == null || !nueva.equals(q.getParameter("confirmacion")))
				throw new IllegalArgumentException("Las contraseñas nuevas no coinciden.");
			dao.cambiarClave(Integer.parseInt(s.getAttribute("idUsuario").toString()), q.getParameter("actual"), nueva);
			s.invalidate();
			r.sendRedirect(q.getContextPath() + "/");
			return;
		} catch (IllegalArgumentException e) {
			q.setAttribute("error", e.getMessage());
		} catch (SQLException e) {
			log("Cambio de contraseña revertido", e);
			q.setAttribute("error", "No se pudo cambiar la contraseña.");
		}
		mostrar(q, r);
	}
}