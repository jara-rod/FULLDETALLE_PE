package servlet;

import dao.DAOFactory;
import entidades.Cliente;
import interfaces.ClienteDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.UUID;
import java.util.Locale;

@WebServlet("/clientes")
public class ClienteServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private static final String VISTA = "/WEB-INF/vistas/clientes/clientes.jsp";
	private final ClienteDAO dao = DAOFactory.getDAOFactory(DAOFactory.MYSQL).getClienteDAO();

	private boolean autorizado(HttpServletRequest req, HttpServletResponse resp) throws IOException {
		HttpSession s = req.getSession(false);
		if (s == null || s.getAttribute("idUsuario") == null) {
			resp.sendRedirect(req.getContextPath() + "/");
			return false;
		}
		Object rol = s.getAttribute("rol");
		if (!"ADMINISTRADOR".equals(rol) && !"VENDEDOR".equals(rol)) {
			resp.sendError(403);
			return false;
		}
		return true;
	}

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		if (!autorizado(req, resp))
			return;
		HttpSession s = req.getSession(false);
		if (s.getAttribute("csrfClientes") == null)
			s.setAttribute("csrfClientes", UUID.randomUUID().toString());
		Object mensaje = s.getAttribute("mensajeCliente");
		if (mensaje != null) {
			req.setAttribute("mensaje", mensaje);
			s.removeAttribute("mensajeCliente");
		}
		try {
			if ("editar".equals(req.getParameter("accion"))) {
				Cliente c = dao.buscarPorId(id(req.getParameter("id")));
				if (c == null) {
					resp.sendError(404);
					return;
				}
				req.setAttribute("cliente", c);
			}
			mostrar(req, resp);
		} catch (IllegalArgumentException e) {
			resp.sendError(400);
		} catch (SQLException e) {
			log("Error al consultar clientes", e);
			resp.sendError(500, "No se pudo consultar los clientes.");
		}
	}

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		if (!autorizado(req, resp))
			return;
		req.setCharacterEncoding("UTF-8");
		HttpSession s = req.getSession(false);
		Object token = s.getAttribute("csrfClientes");
		if (token == null || !token.equals(req.getParameter("csrf"))) {
			resp.sendError(403);
			return;
		}
		String accion = texto(req, "accion");
		try {
			boolean ok;
			switch (accion) {
			case "registrar":
			case "actualizar":
				Cliente c = new Cliente();
				c.setIdCliente("actualizar".equals(accion) ? id(req.getParameter("id")) : 0);
				c.setDni(texto(req, "dni"));
				c.setNombres(texto(req, "nombres"));
				c.setApellidos(texto(req, "apellidos"));
				c.setTelefono(texto(req, "telefono"));
				c.setCorreo(texto(req, "correo").toLowerCase(Locale.ROOT));
				req.setAttribute("cliente", c);
				validar(c);
				ok = "registrar".equals(accion) ? dao.registrar(c) : dao.actualizar(c);
				break;
			case "eliminar":
				if (!"ADMINISTRADOR".equals(s.getAttribute("rol"))) {
					resp.sendError(403);
					return;
				}
				ok = dao.eliminar(id(req.getParameter("id")));
				break;
			default:
				resp.sendError(400);
				return;
			}
			if (!ok)
				throw new IllegalArgumentException("No se encontró el cliente o no hubo cambios.");
			s.setAttribute("mensajeCliente", "Operación realizada correctamente.");
			resp.sendRedirect(req.getContextPath() + "/clientes");
			return;
		} catch (IllegalArgumentException e) {
			req.setAttribute("error", e.getMessage());
		} catch (SQLException e) {
			if (e.getErrorCode() == 1062)
				req.setAttribute("error", "El DNI o correo electrónico ya se encuentra registrado.");
			else if (e.getErrorCode() == 1451)
				req.setAttribute("error", "No se puede eliminar: el cliente tiene pedidos o cuentas asociados.");
			else {
				log("Error al guardar cliente", e);
				req.setAttribute("error", "No se pudo realizar la operación.");
			}
		}
		try {
			mostrar(req, resp);
		} catch (SQLException e) {
			log("Error al consultar clientes", e);
			resp.sendError(500, "No se pudo consultar los clientes.");
		}
	}

	private void mostrar(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException, SQLException {
		String q = texto(req, "q");
		if (q.length() > 120)
			q = q.substring(0, 120);
		req.setAttribute("q", q);
		req.setAttribute("clientes", dao.listar(q));
		req.setAttribute("tituloPagina", "Mantenimiento de clientes");
		req.setAttribute("moduloActivo", "clientes");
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
		}
		throw new IllegalArgumentException("Identificador inválido.");
	}

	private static void validar(Cliente c) {
		if (!c.getDni().matches("[0-9]{8}"))
			throw new IllegalArgumentException("El DNI debe tener 8 dígitos.");
		if (c.getNombres().isBlank() || c.getNombres().length() > 80)
			throw new IllegalArgumentException("Ingrese nombres válidos (máximo 80 caracteres).");
		if (c.getApellidos().isBlank() || c.getApellidos().length() > 80)
			throw new IllegalArgumentException("Ingrese apellidos válidos (máximo 80 caracteres).");
		if (!c.getTelefono().matches("[0-9+() -]{6,15}") || c.getTelefono().replaceAll("[^0-9]", "").length() < 6)
			throw new IllegalArgumentException("Ingrese un teléfono válido (máximo 15 caracteres).");
		if (c.getCorreo().length() > 120 || !c.getCorreo().matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+"))
			throw new IllegalArgumentException("Ingrese un correo electrónico válido.");
	}
}