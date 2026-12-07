
package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class MysqlConexion {

    private static final String URL =
            "jdbc:mysql://127.0.0.1:3306/FULLDETALLE_DB";

    public static Connection getConexion() throws SQLException {

        String usuario = System.getenv("FULLDETALLE_DB_USER");
        String clave = System.getenv("FULLDETALLE_DB_PASSWORD");

        if (usuario == null) {
            usuario = "root";
        }

        if (clave == null) {
            clave = "";
        }

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            return DriverManager.getConnection(URL, usuario, clave);

        } catch (ClassNotFoundException e) {
            throw new SQLException("No se encontro el driver JDBC", e);
        }
    }
}
