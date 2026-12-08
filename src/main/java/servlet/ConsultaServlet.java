package servlet;

import dao.DAOFactory;
import interfaces.ConsultaDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.List;

@WebServlet({ "/consultar-pedidos", "/stock-insumos", "/ventas-periodo", "/productos-vendidos" })
public class ConsultaServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private final ConsultaDAO dao = DAOFactory.getDAOFactory(DAOFactory.MYSQL).getConsultaDAO();
	private static final List<String> ESTADOS = List.of("PENDIENTE_PAGO", "PAGADO", "EN_PRODUCCION", "LISTO",
			"ENTREGADO", "CANCELADO");

	private String texto(HttpServletRequest req, String n) {
		String v = req.getParameter(n);
		return v == null ? "" : v.trim();
	}

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		HttpSession s = req.getSession(false);
		if (s == null || s.getAttribute("idUsuario") == null) {
			resp.sendRedirect(req.getContextPath() + "/");
			return;
		}
		boolean admin = "ADMINISTRADOR".equals(s.getAttribute("rol"));
		boolean vendedor = "VENDEDOR".equals(s.getAttribute("rol"));
		String modo = req.getServletPath().substring(1);
		boolean reporte = modo.equals("ventas-periodo") || modo.equals("productos-vendidos");
		if ((!admin && !vendedor) || (reporte && !admin)) {
			resp.sendError(403);
			return;
		}
		LocalDate hoy = LocalDate.now(ZoneId.of("America/Lima"));
		LocalDate desde = hoy.withDayOfMonth(1), hasta = hoy;
		String q = texto(req, "q"), estado = texto(req, "estado");
		boolean critico = "1".equals(req.getParameter("critico"));
		ConsultaDAO.Resultado resultado;
		String titulo, subtitulo;
		List<String> columnas;
		try {
			if (q.length() > 120 || (!estado.isEmpty() && !ESTADOS.contains(estado))) {
				resp.sendError(400);
				return;
			}
			if (!modo.equals("stock-insumos")) {
				if (!texto(req, "desde").isEmpty())
					desde = LocalDate.parse(texto(req, "desde"));
				if (!texto(req, "hasta").isEmpty())
					hasta = LocalDate.parse(texto(req, "hasta"));
				if (desde.isAfter(hasta) || desde.getYear() < 1900 || hasta.getYear() > 9998) {
					resp.sendError(400, "Rango de fechas inválido.");
					return;
				}
			}
			switch (modo) {
			case "consultar-pedidos":
				titulo = "Consulta de pedidos";
				subtitulo = "Consulta las órdenes registradas por fecha, cliente y estado.";
				columnas = List.of("N.º pedido", "Cliente", "Fecha de registro", "Estado", "Total (S/)");
				resultado = dao.pedidos(q, estado, desde, hasta);
				break;
			case "stock-insumos":
				titulo = "Stock de insumos";
				subtitulo = "Existencias de insumos activos y alertas de reposición.";
				columnas = List.of("Código", "Insumo", "Unidad", "Stock mínimo", "Stock actual", "Situación");
				resultado = dao.stock(q, critico);
				break;
			case "ventas-periodo":
				titulo = "Ventas por periodo";
				subtitulo = "Ventas con pago aprobado, según su fecha de validación.";
				columnas = List.of("N.º pedido", "Cliente", "Fecha de validación", "Importe (S/)");
				resultado = dao.ventas(desde, hasta);
				break;
			case "productos-vendidos":
				titulo = "Productos vendidos";
				subtitulo = "Productos de pedidos con pago aprobado, ordenados por unidades vendidas.";
				columnas = List.of("Código", "Producto", "Unidades", "Importe (S/)");
				resultado = dao.productosVendidos(desde, hasta);
				break;
			default:
				resp.sendError(404);
				return;
			}
		} catch (DateTimeParseException ex) {
			resp.sendError(400, "Fecha inválida.");
			return;
		} catch (SQLException ex) {
			log("Error al consultar " + modo, ex);
			resp.sendError(500, "No se pudo obtener la información.");
			return;
		}
		req.setAttribute("modo", modo);
		req.setAttribute("moduloActivo", modo);
		req.setAttribute("tituloPagina", titulo);
		req.setAttribute("subtitulo", subtitulo);
		req.setAttribute("columnas", columnas);
		req.setAttribute("resultado", resultado);
		req.setAttribute("desde", desde);
		req.setAttribute("hasta", hasta);
		req.setAttribute("q", q);
		req.setAttribute("estado", estado);
		req.setAttribute("estados", ESTADOS);
		req.setAttribute("critico", critico);
		req.setAttribute("reporte", reporte);
		req.getRequestDispatcher("/WEB-INF/vistas/consultas/consultas.jsp").forward(req, resp);
	}
}