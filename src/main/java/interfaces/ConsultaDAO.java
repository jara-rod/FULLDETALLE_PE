package interfaces;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.math.BigDecimal;

public interface ConsultaDAO {
	record Fila(List<String> celdas, boolean alerta) {
	}

	record Resultado(List<Fila> filas, BigDecimal total) {
	}

	Resultado pedidos(String q, String estado, LocalDate desde, LocalDate hasta) throws SQLException;

	Resultado stock(String q, boolean critico) throws SQLException;

	Resultado ventas(LocalDate desde, LocalDate hasta) throws SQLException;

	Resultado productosVendidos(LocalDate desde, LocalDate hasta) throws SQLException;
}