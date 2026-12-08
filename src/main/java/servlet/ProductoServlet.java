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
import entidades.Producto;
import interfaces.ProductoDAO;

@WebServlet("/productos")
public class ProductoServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private static final String VISTA = "/WEB-INF/vistas/productos/productos.jsp";
	private final ProductoDAO dao = DAOFactory.getDAOFactory(DAOFactory.MYSQL).getProductoDAO();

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
		if (s.getAttribute("csrfProductos") == null)
			s.setAttribute("csrfProductos", UUID.randomUUID().toString());
		Object mensaje = s.getAttribute("mensajeProducto");
		if (mensaje != null) {
			req.setAttribute("mensaje", mensaje);
			s.removeAttribute("mensajeProducto");
		}
		try {
			if ("editar".equals(req.getParameter("accion"))) {
				Producto p = dao.buscarPorId(id(req.getParameter("id")));
				if (p == null) {
					resp.sendError(404);
					return;
				}
				req.setAttribute("producto", p);
			}
			mostrar(req, resp);
		} catch (IllegalArgumentException e) {
			resp.sendError(400);
		} catch (SQLException e) {
			log("Error al consultar productos", e);
			resp.sendError(500, "No se pudo consultar el catálogo.");
		}
	}

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		if (!autorizado(req, resp))
			return;
		req.setCharacterEncoding("UTF-8");
		HttpSession s = req.getSession(false);
		Object token = s.getAttribute("csrfProductos");
		if (token == null || !token.equals(req.getParameter("csrf"))) {
			resp.sendError(403);
			return;
		}
		String accion = texto(req, "accion");
		Producto p = new Producto();
		try {
			boolean ok;
			switch (accion) {
			case "registrar":
			case "actualizar":
				p.setIdProducto("actualizar".equals(accion) ? id(req.getParameter("id")) : 0);
				p.setCodigoProducto(texto(req, "codigo").toUpperCase(Locale.ROOT));
				p.setNombreProducto(texto(req, "nombre"));
				p.setDescripcionProducto(texto(req, "descripcion"));
				p.setObservacionesPreparacion(texto(req, "observaciones"));
				req.setAttribute("producto", p);
				p.setIdCategoria(id(req.getParameter("categoria")));
				String precio = texto(req, "precio");
				if (!precio.matches("[0-9]{1,8}(\\.[0-9]{1,2})?"))
					throw new IllegalArgumentException("Precio inválido: hasta 8 enteros y 2 decimales.");
				p.setPrecioVenta(new BigDecimal(precio).setScale(2));
				validar(p);
				if (dao.listarCategorias().stream().noneMatch(c -> c.getIdCategoria() == p.getIdCategoria()))
					throw new IllegalArgumentException("Seleccione una categoría válida.");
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
				throw new IllegalArgumentException("No se encontró el producto o no hubo cambios.");
			s.setAttribute("mensajeProducto", "Operación realizada correctamente.");
			resp.sendRedirect(req.getContextPath() + "/productos");
			return;
		} catch (IllegalArgumentException e) {
			req.setAttribute("error", e.getMessage());
		} catch (SQLException e) {
			if (e.getErrorCode() == 1062)
				req.setAttribute("error", "El código de producto ya existe.");
			else {
				log("Error al guardar producto", e);
				req.setAttribute("error", "No se pudo guardar el producto.");
			}
		}
		try {
			mostrar(req, resp);
		} catch (SQLException e) {
			log("Error al cargar productos", e);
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
		req.setAttribute("productos", dao.listar(q, estado));
		req.setAttribute("categorias", dao.listarCategorias());
		req.setAttribute("tituloPagina", "Mantenimiento de productos");
		req.setAttribute("moduloActivo", "productos");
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

	private static void validar(Producto p) {
		if (p.getCodigoProducto().isBlank() || p.getCodigoProducto().length() > 15)
			throw new IllegalArgumentException("Código obligatorio, máximo 15 caracteres.");
		if (p.getNombreProducto().isBlank() || p.getNombreProducto().length() > 120)
			throw new IllegalArgumentException("Nombre obligatorio, máximo 120 caracteres.");
		if (p.getDescripcionProducto().isBlank() || p.getDescripcionProducto().length() > 300)
			throw new IllegalArgumentException("Descripción obligatoria, máximo 300 caracteres.");
		if (p.getObservacionesPreparacion().length() > 500)
			throw new IllegalArgumentException("Observaciones: máximo 500 caracteres.");
	}
}