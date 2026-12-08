package interfaces;

import entidades.Cliente;
import java.sql.SQLException;
import java.util.List;

public interface ClienteDAO {
	List<Cliente> listar(String busqueda) throws SQLException;

	Cliente buscarPorId(int id) throws SQLException;

	boolean registrar(Cliente cliente) throws SQLException;

	boolean actualizar(Cliente cliente) throws SQLException;

	boolean eliminar(int id) throws SQLException;
}