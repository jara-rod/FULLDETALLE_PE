package entidades;

import java.math.BigDecimal;

public class Insumo {
	private int idInsumo;
	private String codigoInsumo;
	private String nombreInsumo;
	private String unidadMedida;
	private BigDecimal stockMinimo;
	private BigDecimal stockInicial = BigDecimal.ZERO;
	private BigDecimal stockActual = BigDecimal.ZERO;

	public BigDecimal getStockInicial() {
		return stockInicial;
	}

	public void setStockInicial(BigDecimal v) {
		stockInicial = v;
	}

	public BigDecimal getStockActual() {
		return stockActual;
	}

	public void setStockActual(BigDecimal v) {
		stockActual = v;
	}

	private String estadoInsumo = "A";

	public int getIdInsumo() {
		return idInsumo;
	}

	public void setIdInsumo(int v) {
		idInsumo = v;
	}

	public String getCodigoInsumo() {
		return codigoInsumo;
	}

	public void setCodigoInsumo(String v) {
		codigoInsumo = v;
	}

	public String getNombreInsumo() {
		return nombreInsumo;
	}

	public void setNombreInsumo(String v) {
		nombreInsumo = v;
	}

	public String getUnidadMedida() {
		return unidadMedida;
	}

	public void setUnidadMedida(String v) {
		unidadMedida = v;
	}

	public BigDecimal getStockMinimo() {
		return stockMinimo;
	}

	public void setStockMinimo(BigDecimal v) {
		stockMinimo = v;
	}

	public String getEstadoInsumo() {
		return estadoInsumo;
	}

	public void setEstadoInsumo(String v) {
		estadoInsumo = v;
	}
}