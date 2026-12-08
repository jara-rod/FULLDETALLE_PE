
package interfaces;

import java.sql.SQLException;
import entidades.Usuario;

public interface UsuarioDAO {

    Usuario buscarPorCorreo(String correo)
            throws SQLException;

    boolean registrarUsuario(Usuario usuario)
            throws SQLException;

    boolean actualizarUltimoAcceso(int idUsuario)
            throws SQLException;

}
