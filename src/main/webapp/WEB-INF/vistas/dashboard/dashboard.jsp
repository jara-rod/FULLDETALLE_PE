
<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>

<%
request.setAttribute("tituloPagina", "Panel principal");
request.setAttribute("moduloActivo", "dashboard");

boolean perfilAdmin = "ADMINISTRADOR".equals(session.getAttribute("rol"));
%>

<!DOCTYPE html>
<html lang="es">

<head>

<meta charset="UTF-8">

<meta name="viewport" content="width=device-width, initial-scale=1.0">

<title>FULLDETALLE.PE | Panel principal</title>

<!-- Bootstrap -->

<link rel="stylesheet"
	href="${pageContext.request.contextPath}/assets/vendor/bootstrap/css/bootstrap.min.css">

<!-- Estilos del dashboard -->

<link rel="stylesheet"
	href="${pageContext.request.contextPath}/assets/css/dashboard.css">

</head>

<body class="dashboard-body">

	<div class="dashboard-layout">

		<!-- Menu lateral -->

		<jsp:include page="/WEB-INF/vistas/componentes/menu.jsp" />

		<!-- Fondo del menu movil -->

		<div class="sidebar-overlay" id="sidebarOverlay" aria-hidden="true">
		</div>

		<!-- Contenedor principal -->

		<div class="dashboard-main">

			<!-- Cabecera -->

			<jsp:include page="/WEB-INF/vistas/componentes/cabecera.jsp" />

			<!-- Contenido principal -->

			<main class="dashboard-contenido">

				<div class="dashboard-encabezado">

					<h2>Resumen comercial</h2>

					<p>Bienvenido al sistema de gestión de FULLDETALLE.PE.</p>

				</div>

				<!-- Indicadores comerciales -->

				<section
					class="indicadores-grid ${sessionScope.rol eq 'VENDEDOR' ? 'perfil-vendedor' : ''}">

					<%
					if (perfilAdmin) {
					%>

					<!-- Ventas del mes -->

					<article class="indicador-card">

						<div class="indicador-icono">S/</div>

						<span class="indicador-titulo"> Ventas del mes </span> <strong
							class="indicador-valor"> S/
							${requestScope.dashboard.ventasMes} </strong> <span
							class="indicador-descripcion"> Ventas confirmadas </span>

					</article>

					<%
					}
					%>

					<!-- Pedidos registrados -->

					<article class="indicador-card">

						<div class="indicador-icono">&#9776;</div>

						<span class="indicador-titulo"> Pedidos registrados </span> <strong
							class="indicador-valor">
							${requestScope.dashboard.totalPedidos} </strong> <span
							class="indicador-descripcion"> Total de pedidos </span>

					</article>

					<!-- Clientes registrados -->

					<article class="indicador-card">

						<div class="indicador-icono">&#9823;</div>

						<span class="indicador-titulo"> Clientes registrados </span> <strong
							class="indicador-valor">
							${requestScope.dashboard.totalClientes} </strong> <span
							class="indicador-descripcion"> Total de clientes </span>

					</article>

					<!-- Stock critico -->

					<article class="indicador-card">

						<div class="indicador-icono">!</div>

						<span class="indicador-titulo"> Stock crítico </span> <strong
							class="indicador-valor">
							${requestScope.dashboard.stockCritico} </strong> <span
							class="indicador-descripcion"> Insumos por revisar </span>

					</article>

				</section>

				<!-- Estadisticas y ultimos pedidos -->

				<jsp:include page="/WEB-INF/vistas/componentes/estadisticas.jsp" />

			</main>

			<!-- Pie de pagina -->

			<jsp:include page="/WEB-INF/vistas/componentes/pie.jsp" />

		</div>

	</div>

	<!-- Bootstrap JavaScript -->

	<script
		src="${pageContext.request.contextPath}/assets/vendor/bootstrap/js/bootstrap.bundle.min.js"></script>

	<!-- JavaScript del dashboard -->

	<script src="${pageContext.request.contextPath}/assets/js/dashboard.js"></script>

</body>

</html>
