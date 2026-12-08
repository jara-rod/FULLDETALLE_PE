package modelos;

import java.sql.*;
import java.util.*;
import database.MysqlConexion;
import entidades.Insumo;
import interfaces.InsumoDAO;

public class MySQLInsumoDAO implements InsumoDAO {
	private static final String BASE = "SELECT i.IdInsumo,i.CodigoInsumo,i.NombreInsumo,i.UnidadMedida,i.StockMinimo,i.EstadoInsumo,COALESCE(v.StockActual,0) AS StockActual FROM INSUMO i LEFT JOIN vw_stock_insumo v ON i.IdInsumo=v.IdInsumo ";

	public List<Insumo> listar(String q, String estado) throws SQLException {
		List<Insumo> lista = new ArrayList<>();
		String sql = BASE
				+ "WHERE (LOCATE(?,i.CodigoInsumo)>0 OR LOCATE(?,i.NombreInsumo)>0 OR LOCATE(?,i.UnidadMedida)>0) AND (?='' OR EstadoInsumo=?) ORDER BY i.IdInsumo DESC";
		try (Connection cn = MysqlConexion.getConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
			for (int i = 1; i <= 3; i++)
				ps.setString(i, q);
			ps.setString(4, estado);
			ps.setString(5, estado);
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next())
					lista.add(mapear(rs));
			}
		}
		return lista;
	}

	public Insumo buscarPorId(int id) throws SQLException {
		try (Connection cn = MysqlConexion.getConexion();
				PreparedStatement ps = cn.prepareStatement(BASE + "WHERE i.IdInsumo=?")) {
			ps.setInt(1, id);
			try (ResultSet rs = ps.executeQuery()) {
				return rs.next() ? mapear(rs) : null;
			}
		}
	}

	public boolean registrar(Insumo p) throws SQLException {
		try (Connection cn = MysqlConexion.getConexion()) {
			cn.setAutoCommit(false);
			try {
				int id;
				try (PreparedStatement ps = cn.prepareStatement(
						"INSERT INTO INSUMO(CodigoInsumo,NombreInsumo,UnidadMedida,StockMinimo) VALUES(?,?,?,?)",
						Statement.RETURN_GENERATED_KEYS)) {
					cargar(ps, p);
					if (ps.executeUpdate() != 1)
						throw new SQLException("No se pudo registrar el insumo.");
					try (ResultSet keys = ps.getGeneratedKeys()) {
						if (!keys.next())
							throw new SQLException("No se obtuvo el ID del insumo.");
						id = keys.getInt(1);
					}
				}
				if (p.getStockInicial().signum() > 0) {
					try (PreparedStatement ps = cn.prepareStatement(
							"INSERT INTO MOVIMIENTO_INVENTARIO(IdInsumo,TipoMovimiento,CantidadMovimiento,MotivoMovimiento) VALUES(?,'AJUSTE_ENTRADA',?,'Saldo inicial al registrar insumo')")) {
						ps.setInt(1, id);
						ps.setBigDecimal(2, p.getStockInicial());
						if (ps.executeUpdate() != 1)
							throw new SQLException("No se pudo registrar el saldo inicial.");
					}
				}
				cn.commit();
				return true;
			} catch (SQLException | RuntimeException e) {
				try {
					cn.rollback();
				} catch (SQLException rollback) {
					e.addSuppressed(rollback);
				}
				throw e;
			}
		}
	}

	public boolean actualizar(Insumo p) throws SQLException {
		try (Connection cn = MysqlConexion.getConexion();
				PreparedStatement ps = cn.prepareStatement(
						"UPDATE INSUMO SET CodigoInsumo=?,NombreInsumo=?,UnidadMedida=?,StockMinimo=? WHERE IdInsumo=?")) {
			cargar(ps, p);
			ps.setInt(5, p.getIdInsumo());
			return ps.executeUpdate() == 1;
		}
	}

	public boolean cambiarEstado(int id, String estado) throws SQLException {
		if (!"A".equals(estado) && !"I".equals(estado))
			throw new IllegalArgumentException("Estado inválido.");
		try (Connection cn = MysqlConexion.getConexion();
				PreparedStatement ps = cn.prepareStatement("UPDATE INSUMO SET EstadoInsumo=? WHERE IdInsumo=?")) {
			ps.setString(1, estado);
			ps.setInt(2, id);
			return ps.executeUpdate() == 1;
		}
	}

	private void cargar(PreparedStatement ps, Insumo p) throws SQLException {
		ps.setString(1, p.getCodigoInsumo());
		ps.setString(2, p.getNombreInsumo());
		ps.setString(3, p.getUnidadMedida());
		ps.setBigDecimal(4, p.getStockMinimo());
	}

	private Insumo mapear(ResultSet rs) throws SQLException {
		Insumo p = new Insumo();
		p.setIdInsumo(rs.getInt("IdInsumo"));
		p.setCodigoInsumo(rs.getString("CodigoInsumo"));
		p.setNombreInsumo(rs.getString("NombreInsumo"));
		p.setUnidadMedida(rs.getString("UnidadMedida"));
		p.setStockMinimo(rs.getBigDecimal("StockMinimo"));
		p.setEstadoInsumo(rs.getString("EstadoInsumo"));
		p.setStockActual(rs.getBigDecimal("StockActual"));
		return p;
	}
}