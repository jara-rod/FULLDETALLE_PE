<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>

<%
boolean administrador = "ADMINISTRADOR".equals(session.getAttribute("rol"));
%>

<aside class="sidebar" id="sidebar">

	<!-- Identidad corporativa -->

	<div class="sidebar-brand">

		<img
			src="${pageContext.request.contextPath}/assets/img/logo-fulldetalle.png"
			alt="Full Detalle.pe" class="sidebar-logo"> <span
			class="sidebar-subtitle"> SISTEMA DE GESTIÓN </span>

	</div>

	<!-- Menu de navegacion -->

	<nav class="sidebar-nav">

		<div class="menu-seccion">GENERAL</div>

		<a href="${pageContext.request.contextPath}/dashboard"
			class="menu-link ${requestScope.moduloActivo eq 'dashboard' ? 'activo' : ''}">

			<span class="menu-icono">&#9638;</span> <span>Panel principal</span>

		</a>

		<div class="menu-seccion">MANTENIMIENTOS</div>

		<%
		if (administrador) {
		%>

		<a href="${pageContext.request.contextPath}/productos"
			class="menu-link ${requestScope.moduloActivo eq 'productos' ? 'activo' : ''}">

			<span class="menu-icono">&#9635;</span> <span>Productos</span>

		</a>

		<%
		}
		%>

		<a href="${pageContext.request.contextPath}/clientes"
			class="menu-link ${requestScope.moduloActivo eq 'clientes' ? 'activo' : ''}">

			<span class="menu-icono">&#9823;</span> <span>Clientes</span>

		</a>

		<%
		if (administrador) {
		%>

		<a href="${pageContext.request.contextPath}/insumos"
			class="menu-link ${requestScope.moduloActivo eq 'insumos' ? 'activo' : ''}">

			<span class="menu-icono">&#9636;</span> <span>Insumos</span>

		</a>

		<%
		}
		%>

		<div class="menu-seccion">OPERACIONES</div>

		<a href="${pageContext.request.contextPath}/registrar-pedido"
			class="menu-link ${requestScope.moduloActivo eq 'registrar-pedido' ? 'activo' : ''}">

			<span class="menu-icono">&#10010;</span> <span>Registrar
				pedido</span>

		</a> <a href="${pageContext.request.contextPath}/consultar-pedidos"
			class="menu-link ${requestScope.moduloActivo eq 'consultar-pedidos' ? 'activo' : ''}">

			<span class="menu-icono">&#9776;</span> <span>Consultar
				pedidos</span>

		</a> <a href="${pageContext.request.contextPath}/stock-insumos"
			class="menu-link ${requestScope.moduloActivo eq 'stock-insumos' ? 'activo' : ''}">

			<span class="menu-icono">&#9638;</span> <span>Stock de insumos</span>

		</a>

		<%
		if (administrador) {
		%>

		<a href="${pageContext.request.contextPath}/movimientos-inventario"
			class="menu-link ${requestScope.moduloActivo eq 'movimientos-inventario' ? 'activo' : ''}">
			<span class="menu-icono">&#8644;</span><span>Movimientos de
				inventario</span>
		</a>

		<div class="menu-seccion">REPORTES</div>

		<a href="${pageContext.request.contextPath}/ventas-periodo"
			class="menu-link ${requestScope.moduloActivo eq 'ventas-periodo' ? 'activo' : ''}">

			<span class="menu-icono">&#9652;</span> <span>Ventas por
				periodo</span>

		</a> <a href="${pageContext.request.contextPath}/productos-vendidos"
			class="menu-link ${requestScope.moduloActivo eq 'productos-vendidos' ? 'activo' : ''}">

			<span class="menu-icono">&#9636;</span> <span>Productos
				vendidos</span>

		</a>

		<%
		}
		%>

		<div class="menu-seccion">ADMINISTRACIÓN</div>
		<%
		if (administrador) {
		%>
		<a href="${pageContext.request.contextPath}/usuarios"
			class="menu-link ${requestScope.moduloActivo eq 'usuarios' ? 'activo' : ''}">
			<span class="menu-icono">&#9823;</span><span>Usuarios</span>
		</a>
		<%
		}
		%>
		<a href="${pageContext.request.contextPath}/cambiar-password"
			class="menu-link ${requestScope.moduloActivo eq 'cambiar-password' ? 'activo' : ''}">
			<span class="menu-icono">&#9881;</span><span>Mi contraseña</span>
		</a>
	</nav>

	<!-- Cierre de sesion -->

	<div class="sidebar-footer">

		<form method="post" action="${pageContext.request.contextPath}/logout">

			<button type="submit" class="menu-link menu-logout">

				<span class="menu-icono">&#8618;</span> <span>Cerrar sesión</span>

			</button>

		</form>

	</div>

</aside>