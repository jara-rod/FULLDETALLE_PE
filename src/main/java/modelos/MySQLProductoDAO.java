package modelos;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import database.MysqlConexion;
import entidades.Categoria;
import entidades.Producto;
import interfaces.ProductoDAO;

public class MySQLProductoDAO implements ProductoDAO {
	private static final String BASE = """
			SELECT p.IdProducto, p.CodigoProducto, p.IdCategoria,
			       c.NombreCategoria, p.NombreProducto, p.DescripcionProducto,
			       p.PrecioVenta, p.EstadoProducto, p.ObservacionesPreparacion
			FROM PRODUCTO p INNER JOIN CATEGORIA c ON p.IdCategoria = c.IdCategoria
			""";

	@Override
	public List<Producto> listar(String busqueda, String estado) throws SQLException {
		String sql = BASE + """
				WHERE (LOCATE(?, p.CodigoProducto) > 0 OR LOCATE(?, p.NombreProducto) > 0
				       OR LOCATE(?, c.NombreCategoria) > 0)
				  AND (? = '' OR p.EstadoProducto = ?)
				ORDER BY p.IdProducto DESC
				""";
		List<Producto> productos = new ArrayList<>();
		try (Connection cn = MysqlConexion.getConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
			for (int i = 1; i <= 3; i++)
				ps.setString(i, busqueda);
			ps.setString(4, estado);
			ps.setString(5, estado);
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next())
					productos.add(mapear(rs));
			}
		}
		return productos;
	}

	@Override
	public List<Categoria> listarCategorias() throws SQLException {
		List<Categoria> categorias = new ArrayList<>();
		String sql = "SELECT IdCategoria, CodigoCategoria, NombreCategoria FROM CATEGORIA ORDER BY NombreCategoria";
		try (Connection cn = MysqlConexion.getConexion();
				PreparedStatement ps = cn.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {
			while (rs.next()) {
				Categoria c = new Categoria();
				c.setIdCategoria(rs.getInt("IdCategoria"));
				c.setCodigoCategoria(rs.getString("CodigoCategoria"));
				c.setNombreCategoria(rs.getString("NombreCategoria"));
				categorias.add(c);
			}
		}
		return categorias;
	}

	@Override
	public Producto buscarPorId(int id) throws SQLException {
		try (Connection cn = MysqlConexion.getConexion();
				PreparedStatement ps = cn.prepareStatement(BASE + " WHERE p.IdProducto = ?")) {
			ps.setInt(1, id);
			try (ResultSet rs = ps.executeQuery()) {
				return rs.next() ? mapear(rs) : null;
			}
		}
	}

	@Override
	public boolean registrar(Producto p) throws SQLException {
		String sql = """
				INSERT INTO PRODUCTO (CodigoProducto, IdCategoria, NombreProducto,
				    DescripcionProducto, PrecioVenta, ObservacionesPreparacion)
				VALUES (?, ?, ?, ?, ?, ?)
				""";
		try (Connection cn = MysqlConexion.getConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
			cargar(ps, p);
			return ps.executeUpdate() == 1;
		}
	}

	@Override
	public boolean actualizar(Producto p) throws SQLException {
		String sql = """
				UPDATE PRODUCTO SET CodigoProducto=?, IdCategoria=?, NombreProducto=?,
				    DescripcionProducto=?, PrecioVenta=?, ObservacionesPreparacion=?
				WHERE IdProducto=?
				""";
		try (Connection cn = MysqlConexion.getConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
			cargar(ps, p);
			ps.setInt(7, p.getIdProducto());
			return ps.executeUpdate() == 1;
		}
	}

	@Override
	public boolean cambiarEstado(int id, String estado) throws SQLException {
		if (!"A".equals(estado) && !"I".equals(estado))
			throw new IllegalArgumentException("Estado inválido");
		try (Connection cn = MysqlConexion.getConexion();
				PreparedStatement ps = cn.prepareStatement("UPDATE PRODUCTO SET EstadoProducto=? WHERE IdProducto=?")) {
			ps.setString(1, estado);
			ps.setInt(2, id);
			return ps.executeUpdate() == 1;
		}
	}

	private void cargar(PreparedStatement ps, Producto p) throws SQLException {
		ps.setString(1, p.getCodigoProducto());
		ps.setInt(2, p.getIdCategoria());
		ps.setString(3, p.getNombreProducto());
		ps.setString(4, p.getDescripcionProducto());
		ps.setBigDecimal(5, p.getPrecioVenta());
		ps.setString(6, p.getObservacionesPreparacion());
	}

	private Producto mapear(ResultSet rs) throws SQLException {
		Producto p = new Producto();
		p.setIdProducto(rs.getInt("IdProducto"));
		p.setCodigoProducto(rs.getString("CodigoProducto"));
		p.setIdCategoria(rs.getInt("IdCategoria"));
		p.setNombreCategoria(rs.getString("NombreCategoria"));
		p.setNombreProducto(rs.getString("NombreProducto"));
		p.setDescripcionProducto(rs.getString("DescripcionProducto"));
		p.setPrecioVenta(rs.getBigDecimal("PrecioVenta"));
		p.setEstadoProducto(rs.getString("EstadoProducto"));
		p.setObservacionesPreparacion(rs.getString("ObservacionesPreparacion"));
		return p;
	}
}