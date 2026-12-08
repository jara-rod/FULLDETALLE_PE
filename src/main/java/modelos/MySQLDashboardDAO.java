
package modelos;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import database.MysqlConexion;
import entidades.Dashboard;
import entidades.ResumenPedido;
import interfaces.DashboardDAO;

public class MySQLDashboardDAO implements DashboardDAO {

    @Override
    public Dashboard obtenerResumen(boolean administrador)
            throws SQLException {

        Dashboard dashboard = new Dashboard();

        try (Connection cn = MysqlConexion.getConexion()) {

            if (cn == null) {
                throw new SQLException(
                    "No se pudo establecer la conexion."
                );
            }

            // Indicadores generales

            dashboard.setTotalPedidos(
                contarRegistros(cn,
                    "SELECT COUNT(*) FROM PEDIDO")
            );

            dashboard.setTotalClientes(
                contarRegistros(cn,
                    "SELECT COUNT(*) FROM CLIENTE")
            );

            dashboard.setStockCritico(
                obtenerStockCritico(cn)
            );

            // Estado y ultimos pedidos

            dashboard.setEstadoPedidos(
                obtenerEstadoPedidos(cn)
            );

            dashboard.setUltimosPedidos(
                obtenerUltimosPedidos(cn)
            );

            // Indicadores exclusivos del administrador

            if (administrador) {

                YearMonth mesActual = YearMonth.now(
                    ZoneId.of("America/Lima")
                );

                dashboard.setVentasMes(
                    obtenerVentasMes(cn, mesActual)
                );

                dashboard.setEvolucionVentas(
                    obtenerEvolucionVentas(cn, mesActual)
                );

            }

        }

        return dashboard;

    }

    // Conteo general de registros

    private int contarRegistros(
            Connection cn, String sql)
            throws SQLException {

        try (PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        }

        return 0;

    }

    // Insumos activos con stock critico

    private int obtenerStockCritico(Connection cn)
            throws SQLException {

        String sql = """
            SELECT COUNT(*)
            FROM INSUMO i
            LEFT JOIN vw_stock_insumo v
                ON i.IdInsumo = v.IdInsumo
            WHERE i.EstadoInsumo = 'A'
              AND COALESCE(v.StockActual, 0)
                  <= i.StockMinimo
            """;

        return contarRegistros(cn, sql);

    }

    // Ventas confirmadas del mes actual

    private BigDecimal obtenerVentasMes(
            Connection cn, YearMonth mes)
            throws SQLException {

        String sql = """
            SELECT COALESCE(SUM(Total), 0) AS VentasMes
            FROM vw_ventas_confirmadas
            WHERE FechaValidacion >= ?
              AND FechaValidacion < ?
            """;

        try (PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setDate(1,
                Date.valueOf(mes.atDay(1)));

            ps.setDate(2,
                Date.valueOf(mes.plusMonths(1).atDay(1)));

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    return rs.getBigDecimal("VentasMes");

                }

            }

        }

        return BigDecimal.ZERO;

    }

    // Evolucion comercial de los ultimos seis meses

    private Map<String, BigDecimal> obtenerEvolucionVentas(
            Connection cn, YearMonth mesActual)
            throws SQLException {

        Map<String, BigDecimal> ventas =
                new LinkedHashMap<>();

        YearMonth mesInicial = mesActual.minusMonths(5);

        // Inicializar los seis meses en cero

        for (int i = 0; i < 6; i++) {

            ventas.put(
                mesInicial.plusMonths(i).toString(),
                BigDecimal.ZERO
            );

        }

        String sql = """
            SELECT
                DATE_FORMAT(FechaValidacion, '%Y-%m')
                    AS Periodo,
                COALESCE(SUM(Total), 0) AS TotalVentas
            FROM vw_ventas_confirmadas
            WHERE FechaValidacion >= ?
              AND FechaValidacion < ?
            GROUP BY DATE_FORMAT(FechaValidacion, '%Y-%m')
            ORDER BY Periodo
            """;

        LocalDate fechaInicio = mesInicial.atDay(1);

        LocalDate fechaFin =
                mesActual.plusMonths(1).atDay(1);

        try (PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(fechaInicio));
            ps.setDate(2, Date.valueOf(fechaFin));

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    ventas.put(
                        rs.getString("Periodo"),
                        rs.getBigDecimal("TotalVentas")
                    );

                }

            }

        }

        return ventas;

    }

    // Cantidad de pedidos por estado

    private Map<String, Integer> obtenerEstadoPedidos(
            Connection cn)
            throws SQLException {

        Map<String, Integer> estados =
                new LinkedHashMap<>();

        String sql = """
            SELECT
                EstadoPedido,
                COUNT(*) AS Cantidad
            FROM PEDIDO
            GROUP BY EstadoPedido
            ORDER BY EstadoPedido
            """;

        try (PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                estados.put(
                    rs.getString("EstadoPedido"),
                    rs.getInt("Cantidad")
                );

            }

        }

        return estados;

    }

    // Ultimos cinco pedidos registrados

    private List<ResumenPedido> obtenerUltimosPedidos(
            Connection cn)
            throws SQLException {

        List<ResumenPedido> pedidos =
                new ArrayList<>();

        String sql = """
            SELECT
                p.IdPedido,
                p.NroPedido,
                CONCAT_WS(' ', c.Nombres, c.Apellidos)
                    AS Cliente,
                p.FechaHoraRegistro,
                COALESCE(v.Total, 0) AS Total,
                p.EstadoPedido
            FROM PEDIDO p
            INNER JOIN CLIENTE c
                ON p.IdCliente = c.IdCliente
            LEFT JOIN vw_total_pedido v
                ON p.IdPedido = v.IdPedido
            ORDER BY
                p.FechaHoraRegistro DESC,
                p.IdPedido DESC
            LIMIT 5
            """;

        try (PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                ResumenPedido pedido = new ResumenPedido();

                pedido.setIdPedido(
                    rs.getInt("IdPedido")
                );

                pedido.setNroPedido(
                    rs.getString("NroPedido")
                );

                pedido.setCliente(
                    rs.getString("Cliente")
                );

                pedido.setFechaHoraRegistro(
                    rs.getTimestamp("FechaHoraRegistro")
                      .toLocalDateTime()
                );

                pedido.setTotal(
                    rs.getBigDecimal("Total")
                );

                pedido.setEstadoPedido(
                    rs.getString("EstadoPedido")
                );

                pedidos.add(pedido);

            }

        }

        return pedidos;

    }

}
