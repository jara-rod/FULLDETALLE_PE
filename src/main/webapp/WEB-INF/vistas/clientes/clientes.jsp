<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ page import="java.util.List,entidades.Cliente"%>
<%!private String h(Object v) {
		return v == null ? ""
				: v.toString().replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")
						.replace("'", "&#39;");
	}%>
<%
Cliente c = (Cliente) request.getAttribute("cliente");
if (c == null)
	c = new Cliente();
boolean editar = c.getIdCliente() > 0;
boolean admin = "ADMINISTRADOR".equals(session.getAttribute("rol"));
List<?> clientes = (List<?>) request.getAttribute("clientes");
String url = request.getContextPath() + "/clientes";
String csrf = h(session.getAttribute("csrfClientes"));
%>
<!DOCTYPE html>
<html lang="es">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>FULLDETALLE.PE | Clientes</title>
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/assets/vendor/bootstrap/css/bootstrap.min.css">
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/assets/css/dashboard.css?v=3">
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/assets/css/mantenimientos.css?v=1">
</head>
<body class="dashboard-body">
	<div class="dashboard-layout">
		<jsp:include page="/WEB-INF/vistas/componentes/menu.jsp" />
		<div class="sidebar-overlay" id="sidebarOverlay" aria-hidden="true"></div>
		<div class="dashboard-main">
			<jsp:include page="/WEB-INF/vistas/componentes/cabecera.jsp" />
			<main class="dashboard-contenido">
				<div class="dashboard-encabezado">
					<h2>Cartera de clientes</h2>
					<p>Registra y administra los datos de contacto de tus clientes.</p>
				</div>
				<%
				if (request.getAttribute("mensaje") != null) {
				%>
				<div class="alert alert-success" role="status"><%=h(request.getAttribute("mensaje"))%></div>
				<%
				}
				if (request.getAttribute("error") != null) {
				%>
				<div class="alert alert-danger" role="alert"><%=h(request.getAttribute("error"))%></div>
				<%
				}
				%>
				<div class="catalogo-layout">
					<section class="panel-card mantenimiento-panel">
						<h3 class="panel-titulo"><%=editar ? "Editar cliente" : "Nuevo cliente"%></h3>
						<form method="post" action="<%=h(url)%>">
							<input type="hidden" name="csrf" value="<%=csrf%>"> <input
								type="hidden" name="accion"
								value="<%=editar ? "actualizar" : "registrar"%>"> <input
								type="hidden" name="id" value="<%=c.getIdCliente()%>">
							<div class="mb-3">
								<label for="dni" class="form-label">DNI</label> <input
									class="form-control" id="dni" name="dni" required maxlength="8"
									pattern="[0-9]{8}" inputmode="numeric" placeholder="8 dígitos"
									value="<%=h(c.getDni())%>">
							</div>
							<div class="mb-3">
								<label for="nombres" class="form-label">Nombres</label> <input
									class="form-control" id="nombres" name="nombres" required
									maxlength="80" value="<%=h(c.getNombres())%>">
							</div>
							<div class="mb-3">
								<label for="apellidos" class="form-label">Apellidos</label> <input
									class="form-control" id="apellidos" name="apellidos" required
									maxlength="80" value="<%=h(c.getApellidos())%>">
							</div>
							<div class="mb-3">
								<label for="telefono" class="form-label">Teléfono</label> <input
									class="form-control" type="tel" id="telefono" name="telefono"
									required maxlength="15" value="<%=h(c.getTelefono())%>">
							</div>
							<div class="mb-3">
								<label for="correo" class="form-label">Correo
									electrónico</label> <input class="form-control" type="email"
									id="correo" name="correo" required maxlength="120"
									value="<%=h(c.getCorreo())%>">
							</div>
							<div class="d-flex flex-wrap gap-2">
								<button class="btn btn-marca" type="submit"><%=editar ? "Guardar cambios" : "Registrar cliente"%></button>
								<a class="btn btn-outline-secondary" href="<%=h(url)%>"><%=editar ? "Cancelar" : "Limpiar"%></a>
							</div>
						</form>
					</section>
					<section class="panel-card mantenimiento-panel">
						<h3 class="panel-titulo">
							Clientes registrados <span class="text-muted fs-6">(<%=clientes.size()%>)
							</span>
						</h3>
						<form class="row g-2 mb-3" method="get" action="<%=h(url)%>">
							<div class="col-md">
								<label for="q" class="visually-hidden">Buscar</label> <input
									class="form-control" name="q" id="q"
									placeholder="DNI, nombre, teléfono o correo" maxlength="120"
									value="<%=h(request.getAttribute("q"))%>">
							</div>
							<div class="col-auto">
								<button class="btn btn-marca" type="submit">Buscar</button>
							</div>
							<div class="col-auto">
								<a class="btn btn-outline-secondary" href="<%=h(url)%>">Todos</a>
							</div>
						</form>
						<div class="table-responsive">
							<table class="table tabla-dashboard align-middle">
								<thead>
									<tr>
										<th>DNI</th>
										<th>Cliente</th>
										<th>Teléfono</th>
										<th>Correo</th>
										<th>Acciones</th>
									</tr>
								</thead>
								<tbody>
									<%
									if (clientes.isEmpty()) {
									%><tr>
										<td colspan="5" class="text-center py-4">No se
											encontraron clientes.</td>
									</tr>
									<%
									}
									%>
									<%
									for (Object obj : clientes) {
										Cliente item = (Cliente) obj;
									%>
									<tr>
										<td class="text-nowrap"><%=h(item.getDni())%></td>
										<td><strong><%=h(item.getNombres())%> <%=h(item.getApellidos())%></strong></td>
										<td class="text-nowrap"><%=h(item.getTelefono())%></td>
										<td><%=h(item.getCorreo())%></td>
										<td><div class="d-flex flex-wrap gap-1">
												<a class="btn btn-sm btn-outline-secondary"
													href="<%=h(url)%>?accion=editar&amp;id=<%=item.getIdCliente()%>">Editar</a>
												<%
												if (admin) {
												%>
												<form method="post" action="<%=h(url)%>"
													onsubmit="return confirm('¿Confirma eliminar este cliente? Esta acción no se puede deshacer.');">
													<input type="hidden" name="csrf" value="<%=csrf%>"><input
														type="hidden" name="accion" value="eliminar"> <input
														type="hidden" name="id" value="<%=item.getIdCliente()%>">
													<button class="btn btn-sm btn-outline-danger" type="submit">Eliminar</button>
												</form>
												<%
												}
												%>
											</div></td>
									</tr>
									<%
									}
									%>
								</tbody>
							</table>
						</div>
					</section>
				</div>
			</main>
			<jsp:include page="/WEB-INF/vistas/componentes/pie.jsp" />
		</div>
	</div>
	<script
		src="${pageContext.request.contextPath}/assets/vendor/bootstrap/js/bootstrap.bundle.min.js"></script>
	<script src="${pageContext.request.contextPath}/assets/js/dashboard.js"></script>
</body>
</html>