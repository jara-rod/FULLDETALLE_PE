package modelos;

import database.MysqlConexion;
import interfaces.MovimientoInventarioDAO;
import java.math.BigDecimal;
import java.sql.*;
import java.util.*;

public class MySQLMovimientoInventarioDAO implements MovimientoInventarioDAO {
	public List<Insumo> insumos() throws SQLException {
		List<Insumo> lista = new ArrayList<>();
		String sql = "SELECT v.* FROM vw_stock_insumo v JOIN INSUMO i ON i.IdInsumo=v.IdInsumo WHERE i.EstadoInsumo='A' ORDER BY v.NombreInsumo";
		try (Connection c = MysqlConexion.getConexion();
				PreparedStatement p = c.prepareStatement(sql);
				ResultSet r = p.executeQuery()) {
			while (r.next())
				lista.add(new Insumo(r.getInt("IdInsumo"), r.getString("CodigoInsumo"), r.getString("NombreInsumo"),
						r.getString("UnidadMedida"), r.getBigDecimal("StockMinimo"), r.getBigDecimal("StockActual")));
		}
		return lista;
	}

	public List<Movimiento> historial(int id) throws SQLException {
		List<Movimiento> lista = new ArrayList<>();
		String sql = "SELECT m.IdMovimiento,m.FechaHoraMovimiento,i.CodigoInsumo,i.NombreInsumo,m.TipoMovimiento,m.CantidadMovimiento,m.MotivoMovimiento FROM MOVIMIENTO_INVENTARIO m JOIN INSUMO i ON i.IdInsumo=m.IdInsumo WHERE (?=0 OR m.IdInsumo=?) ORDER BY m.IdMovimiento DESC LIMIT 200";
		try (Connection c = MysqlConexion.getConexion(); PreparedStatement p = c.prepareStatement(sql)) {
			p.setInt(1, id);
			p.setInt(2, id);
			try (ResultSet r = p.executeQuery()) {
				while (r.next())
					lista.add(new Movimiento(r.getInt(1), r.getString(2), r.getString(3), r.getString(4),
							r.getString(5), r.getBigDecimal(6), r.getString(7)));
			}
		}
		return lista;
	}

	public BigDecimal registrar(int id, String operacion, BigDecimal cantidad, String motivo, int usuario)
			throws SQLException {
		if (id <= 0 || usuario <= 0 || cantidad == null || cantidad.signum() < 0 || cantidad.scale() > 3
				|| cantidad.compareTo(new BigDecimal("999999999.999")) > 0 || motivo == null || motivo.isBlank()
				|| motivo.length() > 230 || !Set.of("ENTRADA", "SALIDA", "AJUSTE").contains(operacion))
			throw new IllegalArgumentException("Complete los datos del movimiento correctamente.");
		if (!"AJUSTE".equals(operacion) && cantidad.signum() == 0)
			throw new IllegalArgumentException("La cantidad debe ser mayor que cero.");
		try (Connection c = MysqlConexion.getConexion()) {
			c.setAutoCommit(false);
			try {
				// Bloquea el insumo antes de leer el saldo, serializando movimientos manuales.
				try (PreparedStatement p = c
						.prepareStatement("SELECT EstadoInsumo FROM INSUMO WHERE IdInsumo=? FOR UPDATE")) {
					p.setInt(1, id);
					try (ResultSet r = p.executeQuery()) {
						if (!r.next() || !"A".equals(r.getString(1)))
							throw new IllegalArgumentException("El insumo no existe o está inactivo.");
					}
				}
				BigDecimal anterior = BigDecimal.ZERO;
				try (PreparedStatement p = c
						.prepareStatement("SELECT StockActual FROM vw_stock_insumo WHERE IdInsumo=?")) {
					p.setInt(1, id);
					try (ResultSet r = p.executeQuery()) {
						if (r.next())
							anterior = r.getBigDecimal(1);
					}
				}
				BigDecimal delta = switch (operacion) {
				case "ENTRADA" -> cantidad;
				case "SALIDA" -> cantidad.negate();
				default -> cantidad.subtract(anterior);
				};
				BigDecimal saldo = anterior.add(delta);
				if (saldo.signum() < 0)
					throw new IllegalArgumentException(
							"Stock insuficiente. Saldo disponible: " + anterior.stripTrailingZeros().toPlainString());
				if (delta.signum() == 0)
					throw new IllegalArgumentException(
							"El saldo físico coincide con el saldo actual; no se requiere ajuste.");
				if (delta.abs().compareTo(new BigDecimal("999999999.999")) > 0)
					throw new IllegalArgumentException("La diferencia supera la cantidad máxima permitida.");
				String tipo = delta.signum() > 0 ? "AJUSTE_ENTRADA" : "AJUSTE_SALIDA";
				// El esquema exige orden de compra o ticket para ENTRADA/SALIDA; los registros
				// manuales usan AJUSTE.
				try (PreparedStatement p = c.prepareStatement(
						"INSERT INTO MOVIMIENTO_INVENTARIO(IdInsumo,TipoMovimiento,CantidadMovimiento,MotivoMovimiento) VALUES(?,?,?,?)")) {
					p.setInt(1, id);
					p.setString(2, tipo);
					p.setBigDecimal(3, delta.abs());
					p.setString(4, operacion + " manual | Usuario #" + usuario + " | " + motivo.trim());
					if (p.executeUpdate() != 1)
						throw new SQLException("No se insertó el movimiento.");
				}
				c.commit();
				return saldo;
			} catch (SQLException | RuntimeException e) {
				try {
					c.rollback();
				} catch (SQLException x) {
					e.addSuppressed(x);
				}
				throw e;
			}
		}
	}
}