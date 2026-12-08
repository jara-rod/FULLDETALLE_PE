
package dao;

import interfaces.UsuarioDAO;
import modelos.MySQLUsuarioDAO;

public class MySQLDAOFactory extends DAOFactory {

    @Override
    public UsuarioDAO getUsuarioDAO() {

        return new MySQLUsuarioDAO();

    }
}
