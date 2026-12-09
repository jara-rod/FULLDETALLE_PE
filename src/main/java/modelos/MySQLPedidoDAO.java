package modelos;

import database.MysqlConexion;
import interfaces.PedidoDAO;
import java.sql.*;
import java.math.BigDecimal;
import java.util.*;

public class MySQLPedidoDAO implements PedidoDAO {
	private List<Opcion> opciones(String sql) throws SQLException {
		List<Opcion> lista = new ArrayList<>();
		try (Connection cn = MysqlConexion.getConexion();
				PreparedStatement ps = cn.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {
			while (rs.next())
				lista.add(new Opcion(rs.getInt(1), rs.getString(2)));
		}
		return lista;
	}

	public List<Opcion> clientes() throws SQLException {
		return opciones(
				"SELECT IdCliente,CONCAT(DNI,' - ',Nombres,' ',Apellidos) FROM CLIENTE ORDER BY Nombres,Apellidos");
	}

	public List<Opcion> metodos() throws SQLException {
		return opciones("SELECT IdMetodoPago,NombreMetodo FROM METODO_PAGO ORDER BY NombreMetodo");
	}

	public List<Producto> productos() throws SQLException {
		List<Producto> lista = new ArrayList<>();
		String sql = "SELECT IdProducto,CONCAT(CodigoProducto,' - ',NombreProducto),PrecioVenta FROM PRODUCTO WHERE EstadoProducto='A' ORDER BY NombreProducto";
		try (Connection cn = MysqlConexion.getConexion();
				PreparedStatement ps = cn.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {
			while (rs.next())
				lista.add(new Producto(rs.getInt(1), rs.getString(2), rs.getBigDecimal(3)));
		}
		return lista;
	}

	public List<Pendiente> pendientes() throws SQLException {
		List<Pendiente> lista = new ArrayList<>();
		String sql = "SELECT v.IdPedido,v.NroPedido,CONCAT(c.Nombres,' ',c.Apellidos),v.Total FROM vw_total_pedido v JOIN CLIENTE c ON c.IdCliente=v.IdCliente LEFT JOIN PAGO p ON p.IdPedido=v.IdPedido WHERE v.EstadoPedido='PENDIENTE_PAGO' AND p.IdPago IS NULL ORDER BY v.IdPedido DESC";
		try (Connection cn = MysqlConexion.getConexion();
				PreparedStatement ps = cn.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {
			while (rs.next())
				lista.add(new Pendiente(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getBigDecimal(4)));
		}
		return lista;
	}

	@Override
	public String registrar(int cliente, Map<Integer, Integer> detalle, String dedicatoria, String observaciones)
			throws SQLException {
		if (cliente <= 0 || detalle == null || detalle.isEmpty() || detalle.size() > 50)
			throw new IllegalArgumentException("Seleccione un cliente y al menos un producto.");
		String numero = "PED-"
				+ UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase(Locale.ROOT);
		try (Connection cn = MysqlConexion.getConexion()) {
			cn.setAutoCommit(false);
			try {
				int id;
				try (PreparedStatement ps = cn.prepareStatement(
						"INSERT INTO PEDIDO(NroPedido,IdCliente,Dedicatoria,ObservacionesPedido) VALUES(?,?,?,?)",
						Statement.RETURN_GENERATED_KEYS)) {
					ps.setString(1, numero);
					ps.setInt(2, cliente);
					ps.setString(3, dedicatoria);
					ps.setString(4, observaciones);
					if (ps.executeUpdate() != 1)
						throw new SQLException("No se registró la cabecera.");
					try (ResultSet rs = ps.getGeneratedKeys()) {
						if (!rs.next())
							throw new SQLException("Sin ID generado.");
						id = rs.getInt(1);
					}
				}
				BigDecimal total = BigDecimal.ZERO;
				try (PreparedStatement buscar = cn.prepareStatement(
						"SELECT PrecioVenta FROM PRODUCTO WHERE IdProducto=? AND EstadoProducto='A' FOR UPDATE");
						PreparedStatement insertar = cn.prepareStatement(
								"INSERT INTO DETALLE_PEDIDO(IdPedido,IdProducto,Cantidad,PrecioUnitario) VALUES(?,?,?,?)")) {
					for (Map.Entry<Integer, Integer> e : new TreeMap<>(detalle).entrySet()) {
						if (e.getKey() <= 0 || e.getValue() < 1 || e.getValue() > 9999)
							throw new IllegalArgumentException("Cantidad inválida.");
						buscar.setInt(1, e.getKey());
						BigDecimal precio;
						try (ResultSet rs = buscar.executeQuery()) {
							if (!rs.next())
								throw new IllegalArgumentException("Un producto no existe o está inactivo.");
							precio = rs.getBigDecimal(1);
						}
						total = total.add(precio.multiply(BigDecimal.valueOf(e.getValue())));
						insertar.setInt(1, id);
						insertar.setInt(2, e.getKey());
						insertar.setInt(3, e.getValue());
						insertar.setBigDecimal(4, precio);
						if (insertar.executeUpdate() != 1)
							throw new SQLException("No se registró el detalle.");
					}
				}
				if (total.signum() <= 0 || total.compareTo(new BigDecimal("99999999.99")) > 0)
					throw new IllegalArgumentException("El total debe ser positivo y estar dentro del límite de pago.");
				cn.commit();
				return numero;
			} catch (SQLException | RuntimeException e) {
				try {
					cn.rollback();
				} catch (SQLException r) {
					e.addSuppressed(r);
				}
				throw e;
			}
		}
	}

	@Override
	public void confirmarPago(int pedido, int metodo, String operacion, BigDecimal monto) throws SQLException {
		if (pedido <= 0 || metodo <= 0 || operacion == null || operacion.isBlank() || operacion.length() > 40
				|| monto == null || monto.signum() <= 0)
			throw new IllegalArgumentException("Datos del pago inválidos.");
		try (Connection cn = MysqlConexion.getConexion()) {
			cn.setAutoCommit(false);
			try {
				try (PreparedStatement ps = cn
						.prepareStatement("SELECT EstadoPedido FROM PEDIDO WHERE IdPedido=? FOR UPDATE")) {
					ps.setInt(1, pedido);
					try (ResultSet rs = ps.executeQuery()) {
						if (!rs.next() || !"PENDIENTE_PAGO".equals(rs.getString(1)))
							throw new IllegalArgumentException("El pedido ya no está pendiente de pago.");
					}
				}
				BigDecimal total;
				try (PreparedStatement ps = cn.prepareStatement("SELECT Total FROM vw_total_pedido WHERE IdPedido=?")) {
					ps.setInt(1, pedido);
					try (ResultSet rs = ps.executeQuery()) {
						if (!rs.next())
							throw new SQLException("Pedido no encontrado.");
						total = rs.getBigDecimal(1);
					}
				}
				if (total.compareTo(monto) != 0)
					throw new IllegalArgumentException("El importe recibido no coincide con el total del pedido.");
				try (PreparedStatement ps = cn.prepareStatement(
						"INSERT INTO PAGO(IdPedido,IdMetodoPago,CodigoOperacion,MontoPagado,EstadoPago,FechaValidacion) VALUES(?,?,?,?,'APROBADO',CURRENT_TIMESTAMP)")) {
					ps.setInt(1, pedido);
					ps.setInt(2, metodo);
					ps.setString(3, operacion);
					ps.setBigDecimal(4, total);
					if (ps.executeUpdate() != 1)
						throw new SQLException("No se registró el pago.");
				}
				try (PreparedStatement ps = cn.prepareStatement(
						"UPDATE PEDIDO SET EstadoPedido='PAGADO' WHERE IdPedido=? AND EstadoPedido='PENDIENTE_PAGO'")) {
					ps.setInt(1, pedido);
					if (ps.executeUpdate() != 1)
						throw new SQLException("No se actualizó el pedido.");
				}
				cn.commit();
			} catch (SQLException | RuntimeException e) {
				try {
					cn.rollback();
				} catch (SQLException r) {
					e.addSuppressed(r);
				}
				throw e;
			}
		}
	}
}