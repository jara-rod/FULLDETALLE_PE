package servlet;

import dao.DAOFactory;
import interfaces.AdminUsuarioDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.*;

@WebServlet("/usuarios")
public class UsuarioServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private final AdminUsuarioDAO dao = DAOFactory.getDAOFactory(DAOFactory.MYSQL).getAdminUsuarioDAO();

	private boolean autorizado(HttpServletRequest q, HttpServletResponse r) throws IOException {
		HttpSession s = q.getSession(false);
		if (s == null || s.getAttribute("idUsuario") == null) {
			r.sendRedirect(q.getContextPath() + "/");
			return false;
		}
		if (!"ADMINISTRADOR".equals(s.getAttribute("rol"))) {
			r.sendError(403);
			return false;
		}
		return true;
	}

	private String t(HttpServletRequest q, String campo) {
		return Objects.toString(q.getParameter(campo), "").trim();
	}

	private int id(String s, boolean cero) {
		try {
			int v = Integer.parseInt(s);
			if (v < 0 || (!cero && v == 0))
				throw new NumberFormatException();
			return v;
		} catch (NumberFormatException e) {
			throw new IllegalArgumentException("Seleccione un registro válido.");
		}
	}

	private String password(HttpServletRequest q) {
		String p = q.getParameter("password");
		if (p == null || !p.equals(q.getParameter("confirmacion")))
			throw new IllegalArgumentException("Las contraseñas no coinciden.");
		return p;
	}

	private void mostrar(HttpServletRequest q, HttpServletResponse r) throws IOException, ServletException {
		HttpSession s = q.getSession(false);
		if (s.getAttribute("csrfUsuarios") == null)
			s.setAttribute("csrfUsuarios", UUID.randomUUID().toString());
		q.setAttribute("tituloPagina", "Administración de usuarios");
		q.setAttribute("moduloActivo", "usuarios");
		Object m = s.getAttribute("mensajeUsuario");
		if (m != null) {
			q.setAttribute("mensaje", m);
			s.removeAttribute("mensajeUsuario");
		}
		try {
			String buscar = t(q, "q"), rol = t(q, "filtroRol"), estado = t(q, "filtroEstado");
			if (buscar.length() > 120 || !Set.of("", "ADMINISTRADOR", "VENDEDOR").contains(rol)
					|| !Set.of("", "A", "I").contains(estado))
				throw new IllegalArgumentException("Filtro inválido.");
			String accion = t(q, "accion");
			if (Set.of("editar", "restablecer").contains(accion)) {
				AdminUsuarioDAO.Cuenta cuenta = dao.buscar(id(t(q, "id"), false));
				if (cuenta == null)
					throw new IllegalArgumentException("Usuario inexistente.");
				q.setAttribute("cuenta", cuenta);
				q.setAttribute("modo", accion);
			}
			q.setAttribute("cuentas", dao.listar(buscar, rol, estado));
			q.setAttribute("empleados", dao.empleadosSinCuenta());
			q.getRequestDispatcher("/WEB-INF/vistas/usuarios/usuarios.jsp").forward(q, r);
		} catch (IllegalArgumentException e) {
			r.sendError(400, e.getMessage());
		} catch (SQLException e) {
			log("Consulta de usuarios", e);
			r.sendError(500, "No se pudieron cargar las cuentas.");
		}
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
		Object token = s.getAttribute("csrfUsuarios");
		if (token == null || !token.equals(q.getParameter("csrf"))) {
			r.sendError(403);
			return;
		}
		String accion = t(q, "accion");
		try {
			int actor = id(s.getAttribute("idUsuario").toString(), false);
			switch (accion) {
			case "crear" -> dao.crear(actor, id(t(q, "empleado"), true), t(q, "dni"), t(q, "nombres"),
					t(q, "apellidos"), t(q, "telefono"), t(q, "correo").toLowerCase(Locale.ROOT), t(q, "rol"),
					t(q, "estado"), password(q));
			case "editar" -> dao.editar(actor, id(t(q, "id"), false), t(q, "dni"), t(q, "nombres"), t(q, "apellidos"),
					t(q, "telefono"), t(q, "correo").toLowerCase(Locale.ROOT), t(q, "rol"), t(q, "estado"));
			case "restablecer" -> dao.restablecer(actor, id(t(q, "id"), false), password(q));
			default -> {
				r.sendError(400);
				return;
			}
			}
			s.setAttribute("mensajeUsuario", "Operación realizada correctamente.");
			s.setAttribute("csrfUsuarios", UUID.randomUUID().toString());
			r.sendRedirect(q.getContextPath() + "/usuarios");
			return;
		} catch (IllegalArgumentException e) {
			q.setAttribute("error", e.getMessage());
		} catch (SQLException e) {
			log("Cambio de usuario revertido", e);
			q.setAttribute("error", e.getErrorCode() == 1062 ? "DNI, correo o cuenta de empleado ya registrados."
					: "No se pudo guardar la operación. No se guardaron cambios parciales.");
		}
		mostrar(q, r);
	}
}