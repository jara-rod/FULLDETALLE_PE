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
import modelos.MySQLAdminUsuarioDAO;
import modelos.MySQLMovimientoInventarioDAO;
import modelos.MySQLPedidoDAO;
import modelos.MySQLConsultaDAO;
import modelos.MySQLInsumoDAO;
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

	@Override
	public InsumoDAO getInsumoDAO() {
		return new MySQLInsumoDAO();
	}

	@Override
	public ConsultaDAO getConsultaDAO() {
		return new MySQLConsultaDAO();
	}

	@Override
	public PedidoDAO getPedidoDAO() {
		return new MySQLPedidoDAO();
	}

	@Override
	public MovimientoInventarioDAO getMovimientoInventarioDAO() {
		return new MySQLMovimientoInventarioDAO();
	}

	@Override
	public AdminUsuarioDAO getAdminUsuarioDAO() {
		return new MySQLAdminUsuarioDAO();
	}
}