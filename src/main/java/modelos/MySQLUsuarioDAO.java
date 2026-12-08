
package modelos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

import database.MysqlConexion;
import entidades.Rol;
import entidades.Usuario;
import interfaces.UsuarioDAO;

public class MySQLUsuarioDAO implements UsuarioDAO {

    @Override
    public Usuario buscarPorCorreo(String correo)
            throws SQLException {

        String sql = """
                SELECT
                    u.IdUsuario,
                    u.IdEmpleado,
                    u.IdRol,
                    u.PasswordHash,
                    u.EstadoUsuario,
                    u.UltimoAcceso,
                    e.Nombres,
                    e.Apellidos,
                    e.Correo,
                    r.NombreRol
                FROM USUARIO u
                INNER JOIN EMPLEADO e
                    ON u.IdEmpleado = e.IdEmpleado
                INNER JOIN ROL r
                    ON u.IdRol = r.IdRol
                WHERE e.Correo = ?
                    AND e.EstadoEmpleado = 'A'
                    AND u.EstadoUsuario = 'A'
                """;

        try (Connection cn = MysqlConexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, correo);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    Usuario usuario = new Usuario();

                    usuario.setIdUsuario(
                            rs.getInt("IdUsuario"));

                    usuario.setIdEmpleado(
                            rs.getInt("IdEmpleado"));

                    usuario.setPasswordHash(
                            rs.getString("PasswordHash"));

                    usuario.setEstadoUsuario(
                            rs.getString("EstadoUsuario"));

                    usuario.setNombres(
                            rs.getString("Nombres"));

                    usuario.setApellidos(
                            rs.getString("Apellidos"));

                    usuario.setCorreo(
                            rs.getString("Correo"));

                    Timestamp fecha =
                            rs.getTimestamp("UltimoAcceso");

                    if (fecha != null) {
                        usuario.setUltimoAcceso(
                                fecha.toLocalDateTime());
                    }

                    Rol rol = new Rol(
                            rs.getInt("IdRol"),
                            rs.getString("NombreRol"));

                    usuario.setRol(rol);

                    return usuario;
                }
            }
        }

        return null;
    }

    @Override
    public boolean registrarUsuario(Usuario usuario)
            throws SQLException {

        String sql = """
                INSERT INTO USUARIO
                (IdEmpleado, IdRol,
                 PasswordHash, EstadoUsuario)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection cn = MysqlConexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, usuario.getIdEmpleado());

            ps.setInt(2, usuario.getRol().getIdRol());

            ps.setString(3, usuario.getPasswordHash());

            ps.setString(4, usuario.getEstadoUsuario());

            return ps.executeUpdate() == 1;
        }
    }

    @Override
    public boolean actualizarUltimoAcceso(int idUsuario)
            throws SQLException {

        String sql = """
                UPDATE USUARIO
                SET UltimoAcceso = CURRENT_TIMESTAMP
                WHERE IdUsuario = ?
                """;

        try (Connection cn = MysqlConexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);

            return ps.executeUpdate() == 1;
        }
    }
}
