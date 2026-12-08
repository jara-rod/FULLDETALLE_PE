
package entidades;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ResumenPedido {

    private int idPedido;
    private String nroPedido;
    private String cliente;
    private LocalDateTime fechaHoraRegistro;
    private BigDecimal total;
    private String estadoPedido;

    public ResumenPedido() {
    }

    public int getIdPedido() {
        return idPedido;
    }

    public void setIdPedido(int idPedido) {
        this.idPedido = idPedido;
    }

    public String getNroPedido() {
        return nroPedido;
    }

    public void setNroPedido(String nroPedido) {
        this.nroPedido = nroPedido;
    }

    public String getCliente() {
        return cliente;
    }

    public void setCliente(String cliente) {
        this.cliente = cliente;
    }

    public LocalDateTime getFechaHoraRegistro() {
        return fechaHoraRegistro;
    }

    public void setFechaHoraRegistro(
            LocalDateTime fechaHoraRegistro) {

        this.fechaHoraRegistro = fechaHoraRegistro;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public String getEstadoPedido() {
        return estadoPedido;
    }

    public void setEstadoPedido(String estadoPedido) {
        this.estadoPedido = estadoPedido;
    }

}
