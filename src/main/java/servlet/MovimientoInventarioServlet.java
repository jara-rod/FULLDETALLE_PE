package servlet;

import dao.DAOFactory;
import interfaces.MovimientoInventarioDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.*;

@WebServlet("/movimientos-inventario")
public class MovimientoInventarioServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private final MovimientoInventarioDAO dao = DAOFactory.getDAOFactory(DAOFactory.MYSQL).getMovimientoInventarioDAO();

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

	private int id(String s) {
		try {
			int n = Integer.parseInt(s);
			if (n <= 0)
				throw new NumberFormatException();
			return n;
		} catch (NumberFormatException e) {
			throw new IllegalArgumentException("Seleccione un insumo válido.");
		}
	}

	private void mostrar(HttpServletRequest q, HttpServletResponse r) throws IOException, ServletException {
		HttpSession s = q.getSession(false);
		if (s.getAttribute("csrfMovimientos") == null)
			s.setAttribute("csrfMovimientos", UUID.randomUUID().toString());
		q.setAttribute("tituloPagina", "Movimientos de inventario");
		q.setAttribute("moduloActivo", "movimientos-inventario");
		Object m = s.getAttribute("mensajeMovimiento");
		if (m != null) {
			q.setAttribute("mensaje", m);
			s.removeAttribute("mensajeMovimiento");
		}
		try {
			int filtro = 0;
			String f = q.getParameter("filtro");
			if (f != null && !f.isBlank() && !"0".equals(f))
				filtro = id(f);
			q.setAttribute("filtro", filtro);
			q.setAttribute("insumos", dao.insumos());
			q.setAttribute("historial", dao.historial(filtro));
			q.getRequestDispatcher("/WEB-INF/vistas/inventario/movimientos.jsp").forward(q, r);
		} catch (IllegalArgumentException e) {
			r.sendError(400, e.getMessage());
		} catch (SQLException e) {
			log("Error en inventario", e);
			r.sendError(500, "No se pudo cargar inventario.");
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
		Object token = s.getAttribute("csrfMovimientos");
		if (token == null || !token.equals(q.getParameter("csrf"))) {
			r.sendError(403);
			return;
		}
		try {
			String n = Objects.toString(q.getParameter("cantidad"), "").trim();
			if (!n.matches("[0-9]{1,9}(\\.[0-9]{1,3})?"))
				throw new IllegalArgumentException("Cantidad inválida. Máximo tres decimales.");
			BigDecimal saldo = dao.registrar(id(q.getParameter("insumo")),
					Objects.toString(q.getParameter("operacion"), ""), new BigDecimal(n),
					Objects.toString(q.getParameter("motivo"), "").trim(),
					Integer.parseInt(s.getAttribute("idUsuario").toString()));
			s.setAttribute("mensajeMovimiento",
					"Movimiento registrado. Nuevo saldo: " + saldo.stripTrailingZeros().toPlainString());
			s.setAttribute("csrfMovimientos", UUID.randomUUID().toString());
			r.sendRedirect(q.getContextPath() + "/movimientos-inventario");
			return;
		} catch (IllegalArgumentException e) {
			q.setAttribute("error", e.getMessage());
		} catch (SQLException e) {
			log("Movimiento revertido", e);
			q.setAttribute("error", "No se pudo registrar el movimiento. No se guardaron cambios parciales.");
		}
		mostrar(q, r);
	}
}