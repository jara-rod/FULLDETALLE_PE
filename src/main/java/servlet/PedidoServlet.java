package servlet;

import dao.DAOFactory;
import interfaces.PedidoDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.*;

@WebServlet("/registrar-pedido")
public class PedidoServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private final PedidoDAO dao = DAOFactory.getDAOFactory(DAOFactory.MYSQL).getPedidoDAO();

	private boolean autorizado(HttpServletRequest req, HttpServletResponse resp) throws IOException {
		HttpSession s = req.getSession(false);
		if (s == null || s.getAttribute("idUsuario") == null) {
			resp.sendRedirect(req.getContextPath() + "/");
			return false;
		}
		if (!"ADMINISTRADOR".equals(s.getAttribute("rol")) && !"VENDEDOR".equals(s.getAttribute("rol"))) {
			resp.sendError(403);
			return false;
		}
		return true;
	}

	private void mostrar(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		HttpSession s = req.getSession(false);
		if (s.getAttribute("csrfPedidos") == null)
			s.setAttribute("csrfPedidos", UUID.randomUUID().toString());
		req.setAttribute("tituloPagina", "Registro de pedidos");
		req.setAttribute("moduloActivo", "registrar-pedido");
		Object msg = s.getAttribute("mensajePedido");
		if (msg != null) {
			req.setAttribute("mensaje", msg);
			s.removeAttribute("mensajePedido");
		}
		try {
			req.setAttribute("clientes", dao.clientes());
			req.setAttribute("productos", dao.productos());
			if ("ADMINISTRADOR".equals(s.getAttribute("rol"))) {
				req.setAttribute("pendientes", dao.pendientes());
				req.setAttribute("metodos", dao.metodos());
			}
			req.getRequestDispatcher("/WEB-INF/vistas/pedidos/pedidos.jsp").forward(req, resp);
		} catch (SQLException e) {
			log("Error al consultar pedidos", e);
			resp.sendError(500, "No se pudieron cargar los datos.");
		}
	}

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		if (autorizado(req, resp))
			mostrar(req, resp);
	}

	private String texto(HttpServletRequest req, String nombre, int max) {
		String v = Objects.toString(req.getParameter(nombre), "").trim();
		if (v.length() > max)
			throw new IllegalArgumentException("Un campo supera el tamaño permitido.");
		return v;
	}

	private int entero(String v) {
		try {
			int n = Integer.parseInt(v);
			if (n <= 0)
				throw new NumberFormatException();
			return n;
		} catch (NumberFormatException e) {
			throw new IllegalArgumentException("Seleccione valores válidos.");
		}
	}

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		if (!autorizado(req, resp))
			return;
		req.setCharacterEncoding("UTF-8");
		HttpSession s = req.getSession(false);
		Object token = s.getAttribute("csrfPedidos");
		if (token == null || !token.equals(req.getParameter("csrf"))) {
			resp.sendError(403);
			return;
		}
		try {
			String accion = texto(req, "accion", 20);
			if ("registrar".equals(accion)) {
				int cliente = entero(req.getParameter("cliente"));
				String[] ids = req.getParameterValues("producto"), cantidades = req.getParameterValues("cantidad");
				if (ids == null || cantidades == null || ids.length != cantidades.length || ids.length > 50)
					throw new IllegalArgumentException("Agregue productos al pedido.");
				Map<Integer, Integer> detalle = new TreeMap<>();
				for (int i = 0; i < ids.length; i++) {
					if (ids[i].isBlank())
						continue;
					int id = entero(ids[i]), n = entero(cantidades[i]);
					if (n > 9999)
						throw new IllegalArgumentException("Cantidad máxima: 9999.");
					detalle.merge(id, n, Integer::sum);
				}
				String numero = dao.registrar(cliente, detalle, texto(req, "dedicatoria", 500),
						texto(req, "observaciones", 500));
				s.setAttribute("mensajePedido", "Pedido " + numero + " registrado correctamente. Pendiente de pago.");
			} else if ("pago".equals(accion)) {
				if (!"ADMINISTRADOR".equals(s.getAttribute("rol"))) {
					resp.sendError(403);
					return;
				}
				if (!"si".equals(req.getParameter("verificado")))
					throw new IllegalArgumentException("Confirme que verificó el pago recibido.");
				String monto = texto(req, "monto", 12);
				if (!monto.matches("[0-9]{1,8}(\\.[0-9]{1,2})?"))
					throw new IllegalArgumentException("Importe inválido.");
				dao.confirmarPago(entero(req.getParameter("pedido")), entero(req.getParameter("metodo")),
						texto(req, "operacion", 40), new BigDecimal(monto));
				s.setAttribute("mensajePedido",
						"Pago confirmado correctamente. El pedido ya figura en los reportes de ventas.");
			} else {
				resp.sendError(400);
				return;
			}
			s.setAttribute("csrfPedidos", UUID.randomUUID().toString());
			resp.sendRedirect(req.getContextPath() + "/registrar-pedido");
			return;
		} catch (IllegalArgumentException e) {
			req.setAttribute("error", e.getMessage());
		} catch (SQLException e) {
			log("Transacción de pedidos revertida", e);
			req.setAttribute("error",
					e.getErrorCode() == 1062 ? "Código de operación repetido o pedido con pago registrado."
							: "No se pudo completar la transacción. No se guardaron cambios parciales.");
		}
		mostrar(req, resp);
	}
}