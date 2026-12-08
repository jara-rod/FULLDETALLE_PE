
package entidades;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Dashboard {

    private BigDecimal ventasMes;
    private int totalPedidos;
    private int totalClientes;
    private int stockCritico;

    private Map<String, BigDecimal> evolucionVentas =
            new LinkedHashMap<>();

    private Map<String, Integer> estadoPedidos =
            new LinkedHashMap<>();

    private List<ResumenPedido> ultimosPedidos =
            new ArrayList<>();

    public Dashboard() {
    }

    public BigDecimal getVentasMes() {
        return ventasMes;
    }

    public void setVentasMes(BigDecimal ventasMes) {
        this.ventasMes = ventasMes;
    }

    public int getTotalPedidos() {
        return totalPedidos;
    }

    public void setTotalPedidos(int totalPedidos) {
        this.totalPedidos = totalPedidos;
    }

    public int getTotalClientes() {
        return totalClientes;
    }

    public void setTotalClientes(int totalClientes) {
        this.totalClientes = totalClientes;
    }

    public int getStockCritico() {
        return stockCritico;
    }

    public void setStockCritico(int stockCritico) {
        this.stockCritico = stockCritico;
    }

    public Map<String, BigDecimal> getEvolucionVentas() {
        return evolucionVentas;
    }

    public void setEvolucionVentas(
            Map<String, BigDecimal> evolucionVentas) {

        this.evolucionVentas = evolucionVentas;
    }

    public Map<String, Integer> getEstadoPedidos() {
        return estadoPedidos;
    }

    public void setEstadoPedidos(
            Map<String, Integer> estadoPedidos) {

        this.estadoPedidos = estadoPedidos;
    }

    public List<ResumenPedido> getUltimosPedidos() {
        return ultimosPedidos;
    }

    public void setUltimosPedidos(
            List<ResumenPedido> ultimosPedidos) {

        this.ultimosPedidos = ultimosPedidos;
    }

}
