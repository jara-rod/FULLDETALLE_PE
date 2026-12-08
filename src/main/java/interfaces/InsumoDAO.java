package interfaces;

import java.sql.SQLException;
import java.util.List;
import entidades.Insumo;

public interface InsumoDAO {
	List<Insumo> listar(String busqueda, String estado) throws SQLException;

	Insumo buscarPorId(int id) throws SQLException;

	boolean registrar(Insumo insumo) throws SQLException;

	boolean actualizar(Insumo insumo) throws SQLException;

	boolean cambiarEstado(int id, String estado) throws SQLException;
}