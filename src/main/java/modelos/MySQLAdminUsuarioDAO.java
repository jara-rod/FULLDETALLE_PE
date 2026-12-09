package modelos;

import database.MysqlConexion;
import interfaces.AdminUsuarioDAO;
import utilidades.PasswordUtil;
import java.sql.*;
import java.util.*;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

public class MySQLAdminUsuarioDAO implements AdminUsuarioDAO {
	private static final String BASE = "SELECT u.IdUsuario,e.IdEmpleado,e.DNI,e.Nombres,e.Apellidos,e.Telefono,e.Correo,r.NombreRol,u.EstadoUsuario,e.EstadoEmpleado,u.UltimoAcceso FROM USUARIO u JOIN EMPLEADO e ON e.IdEmpleado=u.IdEmpleado JOIN ROL r ON r.IdRol=u.IdRol ";

	private Cuenta map(ResultSet r) throws SQLException {
		return new Cuenta(r.getInt(1), r.getInt(2), r.getString(3), r.getString(4), r.getString(5), r.getString(6),
				r.getString(7), r.getString(8), r.getString(9), r.getString(10), r.getString(11));
	}

	public List<Cuenta> listar(String q, String rol, String estado) throws SQLException {
		List<Cuenta> lista = new ArrayList<>();
		String sql = BASE
				+ "WHERE LOCATE(?,CONCAT_WS(' ',e.DNI,e.Nombres,e.Apellidos,e.Correo))>0 AND (?='' OR r.NombreRol=?) AND (?='' OR u.EstadoUsuario=?) ORDER BY e.Nombres,e.Apellidos";
		try (Connection c = MysqlConexion.getConexion(); PreparedStatement p = c.prepareStatement(sql)) {
			p.setString(1, q);
			p.setString(2, rol);
			p.setString(3, rol);
			p.setString(4, estado);
			p.setString(5, estado);
			try (ResultSet r = p.executeQuery()) {
				while (r.next())
					lista.add(map(r));
			}
		}
		return lista;
	}

	public Cuenta buscar(int id) throws SQLException {
		try (Connection c = MysqlConexion.getConexion()) {
			return buscar(c, id);
		}
	}

	private Cuenta buscar(Connection c, int id) throws SQLException {
		try (PreparedStatement p = c.prepareStatement(BASE + "WHERE u.IdUsuario=?")) {
			p.setInt(1, id);
			try (ResultSet r = p.executeQuery()) {
				return r.next() ? map(r) : null;
			}
		}
	}

	public List<Empleado> empleadosSinCuenta() throws SQLException {
		List<Empleado> lista = new ArrayList<>();
		try (Connection c = MysqlConexion.getConexion();
				PreparedStatement p = c.prepareStatement(
						"SELECT e.IdEmpleado,e.DNI,e.Nombres,e.Apellidos,e.Correo FROM EMPLEADO e LEFT JOIN USUARIO u ON e.IdEmpleado=u.IdEmpleado WHERE u.IdUsuario IS NULL AND e.EstadoEmpleado='A' ORDER BY e.Nombres");
				ResultSet r = p.executeQuery()) {
			while (r.next())
				lista.add(new Empleado(r.getInt(1), r.getString(2), r.getString(3), r.getString(4), r.getString(5)));
		}
		return lista;
	}

	private void bloqueo(Connection c) throws SQLException {
		try (PreparedStatement p = c
				.prepareStatement("SELECT IdRol FROM ROL WHERE NombreRol='ADMINISTRADOR' FOR UPDATE");
				ResultSet r = p.executeQuery()) {
			if (!r.next())
				throw new SQLException("Rol administrador inexistente.");
		}
	}

	private void administrador(Connection c, int actor) throws SQLException {
		bloqueo(c);
		Cuenta a = buscar(c, actor);
		if (a == null || !"ADMINISTRADOR".equals(a.rol()) || !"A".equals(a.estado()) || !"A".equals(a.estadoEmpleado()))
			throw new IllegalArgumentException("Su cuenta no tiene permisos de administración.");
	}

	private int rolId(Connection c, String rol) throws SQLException {
		if (!Set.of("ADMINISTRADOR", "VENDEDOR").contains(rol))
			throw new IllegalArgumentException("Perfil inválido.");
		try (PreparedStatement p = c.prepareStatement("SELECT IdRol FROM ROL WHERE NombreRol=?")) {
			p.setString(1, rol);
			try (ResultSet r = p.executeQuery()) {
				if (!r.next())
					throw new IllegalArgumentException("Perfil no registrado.");
				return r.getInt(1);
			}
		}
	}

	private void estadoValido(String s) {
		if (!Set.of("A", "I").contains(s))
			throw new IllegalArgumentException("Estado inválido.");
	}

	private void datos(String dni, String n, String a, String t, String correo) {
		if (!dni.matches("[0-9]{8}") || n.isBlank() || n.length() > 80 || a.isBlank() || a.length() > 80
				|| !t.matches("[0-9+() .-]{5,15}") || correo.length() > 120
				|| !correo.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+"))
			throw new IllegalArgumentException("Revise DNI, nombres, apellidos, teléfono y correo.");
	}

	private void clave(String s) {
		if (s == null || s.length() < 12 || s.length() > 128 || s.isBlank())
			throw new IllegalArgumentException("La contraseña debe contener entre 12 y 128 caracteres.");
	}

	private void cargar(PreparedStatement p, String dni, String n, String a, String t, String correo)
			throws SQLException {
		p.setString(1, dni);
		p.setString(2, n);
		p.setString(3, a);
		p.setString(4, t);
		p.setString(5, correo);
	}

	@FunctionalInterface
	private interface Trabajo {
		void ejecutar(Connection c) throws SQLException;
	}

	private void tx(Trabajo t) throws SQLException {
		try (Connection c = MysqlConexion.getConexion()) {
			c.setAutoCommit(false);
			try {
				t.ejecutar(c);
				c.commit();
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

	public void crear(int actor, int empleado, String dni, String n, String a, String t, String correo, String rol,
			String estado, String password) throws SQLException {
		estadoValido(estado);
		clave(password);
		String hash = PasswordUtil.generarHash(password);
		if (empleado == 0)
			datos(dni, n, a, t, correo);
		if (empleado < 0)
			throw new IllegalArgumentException("Empleado inválido.");
		tx(c -> {
			administrador(c, actor);
			int rid = rolId(c, rol);
			int eid = empleado;
			if (eid == 0) {
				try (PreparedStatement p = c.prepareStatement(
						"INSERT INTO EMPLEADO(DNI,Nombres,Apellidos,Telefono,Correo) VALUES(?,?,?,?,?)",
						Statement.RETURN_GENERATED_KEYS)) {
					cargar(p, dni, n, a, t, correo);
					p.executeUpdate();
					try (ResultSet r = p.getGeneratedKeys()) {
						if (!r.next())
							throw new SQLException("No se obtuvo empleado.");
						eid = r.getInt(1);
					}
				}
			} else {
				try (PreparedStatement p = c
						.prepareStatement("SELECT EstadoEmpleado FROM EMPLEADO WHERE IdEmpleado=? FOR UPDATE")) {
					p.setInt(1, eid);
					try (ResultSet r = p.executeQuery()) {
						if (!r.next() || !"A".equals(r.getString(1)))
							throw new IllegalArgumentException("Empleado inexistente o inactivo.");
					}
				}
			}
			try (PreparedStatement p = c.prepareStatement(
					"INSERT INTO USUARIO(IdEmpleado,IdRol,PasswordHash,EstadoUsuario) VALUES(?,?,?,?)")) {
				p.setInt(1, eid);
				p.setInt(2, rid);
				p.setString(3, hash);
				p.setString(4, estado);
				p.executeUpdate();
			}
		});
	}

	public void editar(int actor, int id, String dni, String n, String a, String t, String correo, String rol,
			String estado) throws SQLException {
		estadoValido(estado);
		datos(dni, n, a, t, correo);
		tx(c -> {
			administrador(c, actor);
			Cuenta u = buscar(c, id);
			if (u == null)
				throw new IllegalArgumentException("Usuario inexistente.");
			int rid = rolId(c, rol);
			if (actor == id && (!"ADMINISTRADOR".equals(rol) || !"A".equals(estado)))
				throw new IllegalArgumentException(
						"No puede desactivar su cuenta ni quitarse su perfil administrador.");
			if ("A".equals(estado) && !"A".equals(u.estadoEmpleado()))
				throw new IllegalArgumentException("El empleado está inactivo. No se puede activar su cuenta.");
			try (PreparedStatement p = c.prepareStatement(
					"UPDATE EMPLEADO SET DNI=?,Nombres=?,Apellidos=?,Telefono=?,Correo=? WHERE IdEmpleado=?")) {
				cargar(p, dni, n, a, t, correo);
				p.setInt(6, u.empleado());
				p.executeUpdate();
			}
			try (PreparedStatement p = c
					.prepareStatement("UPDATE USUARIO SET IdRol=?,EstadoUsuario=? WHERE IdUsuario=?")) {
				p.setInt(1, rid);
				p.setString(2, estado);
				p.setInt(3, id);
				p.executeUpdate();
			}
		});
	}

	public void restablecer(int actor, int id, String password) throws SQLException {
		if (actor == id)
			throw new IllegalArgumentException("Use Mi contraseña para cambiar su propia clave.");
		clave(password);
		String hash = PasswordUtil.generarHash(password);
		tx(c -> {
			administrador(c, actor);
			if (buscar(c, id) == null)
				throw new IllegalArgumentException("Usuario inexistente.");
			try (PreparedStatement p = c.prepareStatement("UPDATE USUARIO SET PasswordHash=? WHERE IdUsuario=?")) {
				p.setString(1, hash);
				p.setInt(2, id);
				p.executeUpdate();
			}
		});
	}

	public void cambiarClave(int id, String actual, String nueva) throws SQLException {
		clave(nueva);
		if (actual == null || actual.length() > 128 || actual.isBlank())
			throw new IllegalArgumentException("Ingrese su contraseña actual.");
		if (actual.equals(nueva))
			throw new IllegalArgumentException("La nueva contraseña debe ser diferente.");
		String hash = PasswordUtil.generarHash(nueva);
		tx(c -> {
			bloqueo(c);
			String anterior;
			try (PreparedStatement p = c.prepareStatement(
					"SELECT u.PasswordHash FROM USUARIO u JOIN EMPLEADO e ON u.IdEmpleado=e.IdEmpleado WHERE u.IdUsuario=? AND u.EstadoUsuario='A' AND e.EstadoEmpleado='A' FOR UPDATE")) {
				p.setInt(1, id);
				try (ResultSet r = p.executeQuery()) {
					if (!r.next())
						throw new IllegalArgumentException("Cuenta no activa.");
					anterior = r.getString(1);
				}
			}
			if (!PasswordUtil.verificarPassword(actual, anterior))
				throw new IllegalArgumentException("La contraseña actual no es correcta.");
			try (PreparedStatement p = c.prepareStatement("UPDATE USUARIO SET PasswordHash=? WHERE IdUsuario=?")) {
				p.setString(1, hash);
				p.setInt(2, id);
				p.executeUpdate();
			}
		});
	}

	public Acceso acceso(int id) throws SQLException {
		String sql = "SELECT r.NombreRol,u.EstadoUsuario,e.EstadoEmpleado,u.PasswordHash,e.Nombres,e.Apellidos,e.Correo FROM USUARIO u JOIN EMPLEADO e ON e.IdEmpleado=u.IdEmpleado JOIN ROL r ON r.IdRol=u.IdRol WHERE u.IdUsuario=?";
		try (Connection c = MysqlConexion.getConexion(); PreparedStatement p = c.prepareStatement(sql)) {
			p.setInt(1, id);
			try (ResultSet r = p.executeQuery()) {
				if (!r.next())
					return null;
				String rol = r.getString(1);
				boolean activo = "A".equals(r.getString(2)) && "A".equals(r.getString(3))
						&& Set.of("ADMINISTRADOR", "VENDEDOR").contains(rol);
				String material = String.join("\u001f", r.getString(1), r.getString(4), r.getString(5), r.getString(6),
						r.getString(7));
				try {
					String huella = Base64.getEncoder().encodeToString(
							MessageDigest.getInstance("SHA-256").digest(material.getBytes(StandardCharsets.UTF_8)));
					return new Acceso(rol, huella, activo);
				} catch (java.security.NoSuchAlgorithmException e) {
					throw new IllegalStateException(e);
				}
			}
		}
	}
}