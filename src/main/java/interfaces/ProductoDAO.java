package interfaces;

import java.sql.SQLException;
import java.util.List;
import entidades.Producto;
import entidades.Categoria;

public interface ProductoDAO {
	List<Producto> listar(String busqueda, String estado) throws SQLException;

	List<Categoria> listarCategorias() throws SQLException;

	Producto buscarPorId(int id) throws SQLException;

	boolean registrar(Producto producto) throws SQLException;

	boolean actualizar(Producto producto) throws SQLException;

	boolean cambiarEstado(int id, String estado) throws SQLException;
}