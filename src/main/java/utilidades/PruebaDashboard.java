
package utilidades;

import java.sql.SQLException;

import dao.DAOFactory;
import entidades.Dashboard;
import interfaces.DashboardDAO;

public class PruebaDashboard {

    public static void main(String[] args) {

        DAOFactory fabrica =
                DAOFactory.getDAOFactory(DAOFactory.MYSQL);

        DashboardDAO dashboardDAO =
                fabrica.getDashboardDAO();

        try {

            System.out.println(
                "========================================");

            System.out.println("FULLDETALLE.PE");
            System.out.println("PRUEBA DEL DASHBOARD");

            System.out.println(
                "========================================");

            // Prueba del administrador

            Dashboard admin =
                    dashboardDAO.obtenerResumen(true);

            System.out.println();
            System.out.println("PERFIL: ADMINISTRADOR");

            System.out.println(
                "Ventas del mes: S/ "
                + admin.getVentasMes());

            System.out.println(
                "Pedidos registrados: "
                + admin.getTotalPedidos());

            System.out.println(
                "Clientes registrados: "
                + admin.getTotalClientes());

            System.out.println(
                "Stock critico: "
                + admin.getStockCritico());

            System.out.println();
            System.out.println("EVOLUCION DE VENTAS");

            admin.getEvolucionVentas().forEach(
                (periodo, total) -> System.out.println(
                    periodo + ": S/ " + total)
            );

            System.out.println();
            System.out.println("ESTADO DE PEDIDOS");

            System.out.println(
                admin.getEstadoPedidos());

            System.out.println(
                "Ultimos pedidos: "
                + admin.getUltimosPedidos().size());

            // Prueba del vendedor

            Dashboard vendedor =
                    dashboardDAO.obtenerResumen(false);

            System.out.println();
            System.out.println("PERFIL: VENDEDOR");

            System.out.println(
                "Pedidos registrados: "
                + vendedor.getTotalPedidos());

            System.out.println(
                "Clientes registrados: "
                + vendedor.getTotalClientes());

            System.out.println(
                "Stock critico: "
                + vendedor.getStockCritico());

            System.out.println();
            System.out.println("CONTROL DE PERMISOS");

            System.out.println(
                "Ventas generales no consultadas: "
                + (vendedor.getVentasMes() == null));

            System.out.println(
                "Evolucion de ventas restringida: "
                + vendedor.getEvolucionVentas().isEmpty());

            System.out.println(
                "========================================");

            System.out.println(
                "PRUEBA FINALIZADA CORRECTAMENTE");

            System.out.println(
                "========================================");

        } catch (SQLException e) {

            System.out.println(
                "ERROR AL CONSULTAR EL DASHBOARD");

            e.printStackTrace();

        }

    }

}
