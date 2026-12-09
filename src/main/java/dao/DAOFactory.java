package dao;

import interfaces.UsuarioDAO;
import interfaces.DashboardDAO;
import interfaces.ProductoDAO;
import interfaces.ClienteDAO;
import interfaces.InsumoDAO;
import interfaces.ConsultaDAO;
import interfaces.PedidoDAO;
import interfaces.MovimientoInventarioDAO;
import interfaces.AdminUsuarioDAO;

public abstract class DAOFactory {

	public static final int MYSQL = 1;

	public abstract UsuarioDAO getUsuarioDAO();

	public abstract DashboardDAO getDashboardDAO();

	public abstract ProductoDAO getProductoDAO();

	public abstract ClienteDAO getClienteDAO();

	public abstract InsumoDAO getInsumoDAO();

	public abstract ConsultaDAO getConsultaDAO();

	public abstract PedidoDAO getPedidoDAO();

	public abstract MovimientoInventarioDAO getMovimientoInventarioDAO();

	public abstract AdminUsuarioDAO getAdminUsuarioDAO();

	public static DAOFactory getDAOFactory(int tipo) {
		switch (tipo) {
		case MYSQL:
			return new MySQLDAOFactory();
		default:
			throw new IllegalArgumentException("Tipo de base de datos no soportado");
		}
	}
}