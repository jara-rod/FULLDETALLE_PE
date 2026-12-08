package dao;

import interfaces.UsuarioDAO;
import interfaces.DashboardDAO;
import interfaces.ProductoDAO;
import interfaces.ClienteDAO;
import modelos.MySQLUsuarioDAO;
import modelos.MySQLDashboardDAO;
import modelos.MySQLProductoDAO;
import modelos.MySQLClienteDAO;

public class MySQLDAOFactory extends DAOFactory {

	@Override
	public UsuarioDAO getUsuarioDAO() {
		return new MySQLUsuarioDAO();
	}

	@Override
	public DashboardDAO getDashboardDAO() {
		return new MySQLDashboardDAO();
	}

	@Override
	public ProductoDAO getProductoDAO() {
		return new MySQLProductoDAO();
	}

	@Override
	public ClienteDAO getClienteDAO() {
		return new MySQLClienteDAO();
	}
}