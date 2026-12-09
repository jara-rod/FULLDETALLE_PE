package interfaces;

import java.sql.SQLException;
import java.util.List;

public interface AdminUsuarioDAO {
	record Cuenta(int id, int empleado, String dni, String nombres, String apellidos, String telefono, String correo,
			String rol, String estado, String estadoEmpleado, String ultimoAcceso) {
	}

	record Empleado(int id, String dni, String nombres, String apellidos, String correo) {
	}

	record Acceso(String rol, String huella, boolean activo) {
	}

	List<Cuenta> listar(String buscar, String rol, String estado) throws SQLException;

	Cuenta buscar(int id) throws SQLException;

	List<Empleado> empleadosSinCuenta() throws SQLException;

	void crear(int actor, int empleado, String dni, String nombres, String apellidos, String telefono, String correo,
			String rol, String estado, String password) throws SQLException;

	void editar(int actor, int id, String dni, String nombres, String apellidos, String telefono, String correo,
			String rol, String estado) throws SQLException;

	void restablecer(int actor, int id, String password) throws SQLException;

	void cambiarClave(int id, String actual, String nueva) throws SQLException;

	Acceso acceso(int id) throws SQLException;
}