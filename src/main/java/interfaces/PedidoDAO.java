package interfaces;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public interface PedidoDAO {
	record Opcion(int id, String nombre) {
	}

	record Producto(int id, String nombre, BigDecimal precio) {
	}

	record Pendiente(int id, String numero, String cliente, BigDecimal total) {
	}

	List<Opcion> clientes() throws SQLException;

	List<Producto> productos() throws SQLException;

	List<Opcion> metodos() throws SQLException;

	List<Pendiente> pendientes() throws SQLException;

	String registrar(int cliente, Map<Integer, Integer> detalle, String dedicatoria, String observaciones)
			throws SQLException;

	void confirmarPago(int pedido, int metodo, String operacion, BigDecimal monto) throws SQLException;
}