package interfaces;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public interface MovimientoInventarioDAO {
	record Insumo(int id, String codigo, String nombre, String unidad, BigDecimal minimo, BigDecimal saldo) {
	}

	record Movimiento(int id, String fecha, String codigo, String nombre, String tipo, BigDecimal cantidad,
			String motivo) {
	}

	List<Insumo> insumos() throws SQLException;

	List<Movimiento> historial(int idInsumo) throws SQLException;

	BigDecimal registrar(int id, String operacion, BigDecimal cantidad, String motivo, int usuario) throws SQLException;
}