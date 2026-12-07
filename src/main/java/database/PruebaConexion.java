
package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class PruebaConexion {

    public static void main(String[] args) {

        String sql = "SELECT COUNT(*) FROM information_schema.tables "
                   + "WHERE table_schema = DATABASE() "
                   + "AND table_type = 'BASE TABLE'";

        try (Connection cn = MysqlConexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("==============================");
            System.out.println("FULLDETALLE.PE");
            System.out.println("==============================");
            System.out.println("Conexion exitosa");
            System.out.println("Base de datos: " + cn.getCatalog());
            System.out.println("Servidor: " +
                    cn.getMetaData().getDatabaseProductName());

            if (rs.next()) {
                System.out.println("Total de tablas: " + rs.getInt(1));
            }

            System.out.println("==============================");

        } catch (Exception e) {
            System.out.println("Error de conexion:");
            e.printStackTrace();
        }
    }
}
