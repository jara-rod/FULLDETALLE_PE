
package interfaces;

import java.sql.SQLException;

import entidades.Dashboard;

public interface DashboardDAO {

    Dashboard obtenerResumen(boolean administrador)
            throws SQLException;

}
