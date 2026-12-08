
package dao;

import interfaces.UsuarioDAO;
import interfaces.DashboardDAO;

import modelos.MySQLUsuarioDAO;
import modelos.MySQLDashboardDAO;

public class MySQLDAOFactory extends DAOFactory {

    @Override
    public UsuarioDAO getUsuarioDAO() {

        return new MySQLUsuarioDAO();

    }

    @Override
    public DashboardDAO getDashboardDAO() {

        return new MySQLDashboardDAO();

    }

}
