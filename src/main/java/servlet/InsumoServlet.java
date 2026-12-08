package servlet;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Locale;
import java.util.UUID;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import dao.DAOFactory;
import entidades.Insumo;
import interfaces.InsumoDAO;

@WebServlet("/insumos")
public class InsumoServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private static final String VISTA = "/WEB-INF/vistas/insumos/insumos.jsp";
	private final InsumoDAO dao = DAOFactory.getDAOFactory(DAOFactory.MYSQL).getInsumoDAO();

	private boolean autorizado(HttpServletRequest req, HttpServletResponse resp) throws IOException {
		HttpSession s = req.getSession(false);
		if (s == null || s.getAttribute("idUsuario") == null) {
			resp.sendRedirect(req.getContextPath() + "/");
			return false;
		}
		if (!"ADMINISTRADOR".equals(s.getAttribute("rol"))) {
			resp.sendError(HttpServletResponse.SC_FORBIDDEN);
			return false;
		}
		return true;
	}

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		if (!autorizado(req, resp))
			return;
		HttpSession s = req.getSession(false);
		if (s.getAttribute("csrfInsumos") == null)
			s.setAttribute("csrfInsumos", UUID.randomUUID().toString());
		Object mensaje = s.getAttribute("mensajeInsumo");
		if (mensaje != null) {
			req.setAttribute("mensaje", mensaje);
			s.removeAttribute("mensajeInsumo");
		}
		try {
			if ("editar".equals(req.getParameter("accion"))) {
				Insumo p = dao.buscarPorId(id(req.getParameter("id")));
				if (p == null) {
					resp.sendError(404);
					return;
				}
				req.setAttribute("insumo", p);
			}
			mostrar(req, resp);
		} catch (IllegalArgumentException e) {
			resp.sendError(400);
		} catch (SQLException e) {
			log("Error al consultar insumos", e);
			resp.sendError(500, "No se pudo consultar el catálogo.");
		}
	}

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		if (!autorizado(req, resp))
			return;
		req.setCharacterEncoding("UTF-8");
		HttpSession s = req.getSession(false);
		Object token = s.getAttribute("csrfInsumos");
		if (token == null || !token.equals(req.getParameter("csrf"))) {
			resp.sendError(403);
			return;
		}
		String accion = texto(req, "accion");
		Insumo p = new Insumo();
		try {
			boolean ok;
			switch (accion) {
			case "registrar":
			case "actualizar":
				p.setIdInsumo("actualizar".equals(accion) ? id(req.getParameter("id")) : 0);
				p.setCodigoInsumo(texto(req, "codigo").toUpperCase(Locale.ROOT));
				p.setNombreInsumo(texto(req, "nombre"));
				p.setUnidadMedida(texto(req, "unidad"));
				req.setAttribute("insumo", p);
				String minimo = texto(req, "minimo");
				if (!minimo.matches("[0-9]{1,9}(\\.[0-9]{1,3})?"))
					throw new IllegalArgumentException("Stock mínimo inválido: hasta 9 enteros y 3 decimales.");
				p.setStockMinimo(new BigDecimal(minimo).setScale(3));
				if ("registrar".equals(accion)) {
					String inicial = texto(req, "inicial");
					if (!inicial.isEmpty()) {
						if (!inicial.matches("[0-9]{1,9}(\\.[0-9]{1,3})?"))
							throw new IllegalArgumentException(
									"Stock inicial inválido: hasta 9 enteros y 3 decimales.");
						p.setStockInicial(new BigDecimal(inicial).setScale(3));
					}
				}
				validar(p);
				ok = "registrar".equals(accion) ? dao.registrar(p) : dao.actualizar(p);
				break;
			case "estado":
				ok = dao.cambiarEstado(id(req.getParameter("id")), texto(req, "estado"));
				break;
			default:
				resp.sendError(400);
				return;
			}
			if (!ok)
				throw new IllegalArgumentException("No se encontró el insumo o no hubo cambios.");
			s.setAttribute("mensajeInsumo", "Operación realizada correctamente.");
			resp.sendRedirect(req.getContextPath() + "/insumos");
			return;
		} catch (IllegalArgumentException e) {
			req.setAttribute("error", e.getMessage());
		} catch (SQLException e) {
			if (e.getErrorCode() == 1062)
				req.setAttribute("error", "El código de insumo ya existe.");
			else {
				log("Error al guardar insumo", e);
				req.setAttribute("error", "No se pudo guardar el insumo.");
			}
		}
		try {
			mostrar(req, resp);
		} catch (SQLException e) {
			log("Error al cargar insumos", e);
			resp.sendError(500, "No se pudo consultar el catálogo.");
		}
	}

	private void mostrar(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException, SQLException {
		String q = texto(req, "q");
		if (q.length() > 120)
			q = q.substring(0, 120);
		String estado = texto(req, "filtroEstado");
		if (!"A".equals(estado) && !"I".equals(estado))
			estado = "";
		req.setAttribute("q", q);
		req.setAttribute("filtroEstado", estado);
		req.setAttribute("insumos", dao.listar(q, estado));
		req.setAttribute("tituloPagina", "Mantenimiento de insumos");
		req.setAttribute("moduloActivo", "insumos");
		req.getRequestDispatcher(VISTA).forward(req, resp);
	}

	private static String texto(HttpServletRequest req, String nombre) {
		String v = req.getParameter(nombre);
		return v == null ? "" : v.trim();
	}

	private static int id(String valor) {
		try {
			int n = Integer.parseInt(valor);
			if (n > 0)
				return n;
		} catch (NumberFormatException e) {
			/* inválido */ }
		throw new IllegalArgumentException("Identificador inválido.");
	}

	private static void validar(Insumo p) {
		if (p.getCodigoInsumo().isBlank() || p.getCodigoInsumo().length() > 15)
			throw new IllegalArgumentException("Código obligatorio, máximo 15 caracteres.");
		if (p.getNombreInsumo().isBlank() || p.getNombreInsumo().length() > 120)
			throw new IllegalArgumentException("Nombre obligatorio, máximo 120 caracteres.");
		if (p.getUnidadMedida().isBlank() || p.getUnidadMedida().length() > 30)
			throw new IllegalArgumentException("Unidad de medida obligatoria, máximo 30 caracteres.");
	}
}