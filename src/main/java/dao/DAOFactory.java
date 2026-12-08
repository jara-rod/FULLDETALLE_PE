
package dao;

import interfaces.UsuarioDAO;

public abstract class DAOFactory {

    public static final int MYSQL = 1;

    public abstract UsuarioDAO getUsuarioDAO();

    public static DAOFactory getDAOFactory(int tipo) {

        switch (tipo) {

            case MYSQL:
                return new MySQLDAOFactory();

            default:
                throw new IllegalArgumentException(
                        "Tipo de base de datos no soportado");
        }
    }
}
