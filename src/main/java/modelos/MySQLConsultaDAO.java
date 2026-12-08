package modelos;

import database.MysqlConexion;
import interfaces.ConsultaDAO;
import java.sql.*;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class MySQLConsultaDAO implements ConsultaDAO {
	private String cantidad(BigDecimal n) {
		return n.stripTrailingZeros().toPlainString();
	}

	private String dinero(BigDecimal n) {
		return n.setScale(2).toPlainString();
	}

	private void fechas(PreparedStatement ps, int i, LocalDate desde, LocalDate hasta) throws SQLException {
		ps.setDate(i, Date.valueOf(desde));
		ps.setDate(i + 1, Date.valueOf(hasta.plusDays(1)));
	}

	@Override
	public Resultado pedidos(String q, String estado, LocalDate desde, LocalDate hasta) throws SQLException {
		String sql = "SELECT v.NroPedido,CONCAT(c.Nombres,' ',c.Apellidos) Cliente,v.FechaHoraRegistro,v.EstadoPedido,v.Total "
				+ "FROM vw_total_pedido v JOIN CLIENTE c ON v.IdCliente=c.IdCliente "
				+ "WHERE (LOCATE(?,v.NroPedido)>0 OR LOCATE(?,CONCAT(c.Nombres,' ',c.Apellidos))>0 OR LOCATE(?,c.DNI)>0) "
				+ "AND (?='' OR v.EstadoPedido=?) AND v.FechaHoraRegistro>=? AND v.FechaHoraRegistro<? ORDER BY v.FechaHoraRegistro DESC,v.IdPedido DESC";
		List<Fila> filas = new ArrayList<>();
		BigDecimal total = BigDecimal.ZERO;
		try (Connection cn = MysqlConexion.getConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
			for (int i = 1; i <= 3; i++)
				ps.setString(i, q);
			ps.setString(4, estado);
			ps.setString(5, estado);
			fechas(ps, 6, desde, hasta);
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					BigDecimal monto = rs.getBigDecimal("Total");
					total = total.add(monto);
					filas.add(new Fila(List.of(rs.getString("NroPedido"), rs.getString("Cliente"),
							rs.getString("FechaHoraRegistro"), rs.getString("EstadoPedido").replace('_', ' '),
							dinero(monto)), false));
				}
			}
		}
		return new Resultado(filas, total);
	}

	@Override
	public Resultado stock(String q, boolean critico) throws SQLException {
		String sql = "SELECT v.*,i.EstadoInsumo FROM vw_stock_insumo v JOIN INSUMO i ON i.IdInsumo=v.IdInsumo "
				+ "WHERE i.EstadoInsumo='A' AND (LOCATE(?,v.CodigoInsumo)>0 OR LOCATE(?,v.NombreInsumo)>0 OR LOCATE(?,v.UnidadMedida)>0) "
				+ "AND (?=0 OR v.StockActual<=v.StockMinimo) ORDER BY v.NombreInsumo";
		List<Fila> filas = new ArrayList<>();
		try (Connection cn = MysqlConexion.getConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
			for (int i = 1; i <= 3; i++)
				ps.setString(i, q);
			ps.setInt(4, critico ? 1 : 0);
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					BigDecimal minimo = rs.getBigDecimal("StockMinimo"), actual = rs.getBigDecimal("StockActual");
					boolean alerta = actual.compareTo(minimo) <= 0;
					filas.add(new Fila(List.of(rs.getString("CodigoInsumo"), rs.getString("NombreInsumo"),
							rs.getString("UnidadMedida"), cantidad(minimo), cantidad(actual),
							alerta ? "REPOSICIÓN" : "NORMAL"), alerta));
				}
			}
		}
		return new Resultado(filas, BigDecimal.ZERO);
	}

	@Override
	public Resultado ventas(LocalDate desde, LocalDate hasta) throws SQLException {
		String sql = "SELECT v.NroPedido,CONCAT(c.Nombres,' ',c.Apellidos) Cliente,v.FechaValidacion,v.Total FROM vw_ventas_confirmadas v JOIN CLIENTE c ON c.IdCliente=v.IdCliente WHERE v.FechaValidacion>=? AND v.FechaValidacion<? ORDER BY v.FechaValidacion DESC";
		List<Fila> filas = new ArrayList<>();
		BigDecimal total = BigDecimal.ZERO;
		try (Connection cn = MysqlConexion.getConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
			fechas(ps, 1, desde, hasta);
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					BigDecimal monto = rs.getBigDecimal("Total");
					total = total.add(monto);
					filas.add(new Fila(List.of(rs.getString("NroPedido"), rs.getString("Cliente"),
							rs.getString("FechaValidacion"), dinero(monto)), false));
				}
			}
		}
		return new Resultado(filas, total);
	}

	@Override
	public Resultado productosVendidos(LocalDate desde, LocalDate hasta) throws SQLException {
		String sql = "SELECT p.CodigoProducto,p.NombreProducto,SUM(d.Cantidad) Unidades,SUM(d.Cantidad*d.PrecioUnitario) Importe "
				+ "FROM DETALLE_PEDIDO d JOIN PRODUCTO p ON p.IdProducto=d.IdProducto JOIN vw_ventas_confirmadas v ON v.IdPedido=d.IdPedido "
				+ "WHERE v.FechaValidacion>=? AND v.FechaValidacion<? GROUP BY p.IdProducto,p.CodigoProducto,p.NombreProducto ORDER BY Unidades DESC,p.NombreProducto";
		List<Fila> filas = new ArrayList<>();
		BigDecimal total = BigDecimal.ZERO;
		try (Connection cn = MysqlConexion.getConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
			fechas(ps, 1, desde, hasta);
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					BigDecimal monto = rs.getBigDecimal("Importe");
					total = total.add(monto);
					filas.add(new Fila(List.of(rs.getString("CodigoProducto"), rs.getString("NombreProducto"),
							cantidad(rs.getBigDecimal("Unidades")), dinero(monto)), false));
				}
			}
		}
		return new Resultado(filas, total);
	}
}