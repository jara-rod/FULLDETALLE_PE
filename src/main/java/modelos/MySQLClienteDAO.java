package modelos;

import database.MysqlConexion;
import entidades.Cliente;
import interfaces.ClienteDAO;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MySQLClienteDAO implements ClienteDAO {
	private static final String BASE = "SELECT IdCliente,DNI,Nombres,Apellidos,Telefono,Correo FROM CLIENTE";

	@Override
	public List<Cliente> listar(String busqueda) throws SQLException {
		String sql = BASE
				+ " WHERE LOCATE(?, CONCAT_WS(' ',DNI,Nombres,Apellidos,Telefono,Correo)) > 0 ORDER BY IdCliente DESC";
		List<Cliente> lista = new ArrayList<>();
		try (Connection cn = MysqlConexion.getConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
			ps.setString(1, busqueda);
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next())
					lista.add(mapear(rs));
			}
		}
		return lista;
	}

	@Override
	public Cliente buscarPorId(int id) throws SQLException {
		try (Connection cn = MysqlConexion.getConexion();
				PreparedStatement ps = cn.prepareStatement(BASE + " WHERE IdCliente=?")) {
			ps.setInt(1, id);
			try (ResultSet rs = ps.executeQuery()) {
				return rs.next() ? mapear(rs) : null;
			}
		}
	}

	@Override
	public boolean registrar(Cliente c) throws SQLException {
		String sql = "INSERT INTO CLIENTE(DNI,Nombres,Apellidos,Telefono,Correo) VALUES(?,?,?,?,?)";
		try (Connection cn = MysqlConexion.getConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
			cargar(ps, c);
			return ps.executeUpdate() == 1;
		}
	}

	@Override
	public boolean actualizar(Cliente c) throws SQLException {
		String sql = "UPDATE CLIENTE SET DNI=?,Nombres=?,Apellidos=?,Telefono=?,Correo=? WHERE IdCliente=?";
		try (Connection cn = MysqlConexion.getConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
			cargar(ps, c);
			ps.setInt(6, c.getIdCliente());
			return ps.executeUpdate() == 1;
		}
	}

	@Override
	public boolean eliminar(int id) throws SQLException {
		// Las claves foráneas de PEDIDO y CUENTA_CLIENTE protegen el historial.
		try (Connection cn = MysqlConexion.getConexion();
				PreparedStatement ps = cn.prepareStatement("DELETE FROM CLIENTE WHERE IdCliente=?")) {
			ps.setInt(1, id);
			return ps.executeUpdate() == 1;
		}
	}

	private void cargar(PreparedStatement ps, Cliente c) throws SQLException {
		ps.setString(1, c.getDni());
		ps.setString(2, c.getNombres());
		ps.setString(3, c.getApellidos());
		ps.setString(4, c.getTelefono());
		ps.setString(5, c.getCorreo());
	}

	private Cliente mapear(ResultSet rs) throws SQLException {
		Cliente c = new Cliente();
		c.setIdCliente(rs.getInt("IdCliente"));
		c.setDni(rs.getString("DNI"));
		c.setNombres(rs.getString("Nombres"));
		c.setApellidos(rs.getString("Apellidos"));
		c.setTelefono(rs.getString("Telefono"));
		c.setCorreo(rs.getString("Correo"));
		return c;
	}
}