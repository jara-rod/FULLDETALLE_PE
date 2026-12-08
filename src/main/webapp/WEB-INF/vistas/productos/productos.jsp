<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ page import="java.util.List,entidades.Producto,entidades.Categoria"%>
<%!private String h(Object v) {
		return v == null ? ""
				: v.toString().replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")
						.replace("'", "&#39;");
	}%>
<%
Producto p = (Producto) request.getAttribute("producto");
if (p == null)
	p = new Producto();
boolean editar = p.getIdProducto() > 0;
List<Producto> productos = (List<Producto>) request.getAttribute("productos");
List<Categoria> categorias = (List<Categoria>) request.getAttribute("categorias");
String url = request.getContextPath() + "/productos";
String filtro = (String) request.getAttribute("filtroEstado");
String csrf = h(session.getAttribute("csrfProductos"));
%>
<!DOCTYPE html>
<html lang="es">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>FULLDETALLE.PE | Productos</title>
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
					<h2>Catálogo de productos</h2>
					<p>Registra y administra los arreglos florales y regalos del
						negocio.</p>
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
						<h3 class="panel-titulo"><%=editar ? "Editar producto" : "Nuevo producto"%></h3>
						<form method="post" action="<%=h(url)%>">
							<input type="hidden" name="csrf" value="<%=csrf%>"> <input
								type="hidden" name="accion"
								value="<%=editar ? "actualizar" : "registrar"%>"> <input
								type="hidden" name="id" value="<%=p.getIdProducto()%>">
							<div class="mb-3">
								<label for="codigo" class="form-label">Código</label> <input
									class="form-control" id="codigo" name="codigo" maxlength="15"
									required value="<%=h(p.getCodigoProducto())%>">
							</div>
							<div class="mb-3">
								<label for="categoria" class="form-label">Categoría</label> <select
									class="form-select" id="categoria" name="categoria" required>
									<option value="">Seleccione...</option>
									<%
									for (Categoria c : categorias) {
									%>
									<option value="<%=c.getIdCategoria()%>"
										<%=c.getIdCategoria() == p.getIdCategoria() ? "selected" : ""%>><%=h(c.getNombreCategoria())%></option>
									<%
									}
									%>
								</select>
							</div>
							<div class="mb-3">
								<label for="nombre" class="form-label">Nombre</label> <input
									class="form-control" id="nombre" name="nombre" maxlength="120"
									required value="<%=h(p.getNombreProducto())%>">
							</div>
							<div class="mb-3">
								<label for="descripcion" class="form-label">Descripción</label>
								<textarea class="form-control" id="descripcion"
									name="descripcion" maxlength="300" rows="2" required><%=h(p.getDescripcionProducto())%></textarea>
							</div>
							<div class="mb-3">
								<label for="precio" class="form-label">Precio de venta
									(S/)</label> <input class="form-control" id="precio" name="precio"
									type="number" min="0" max="99999999.99" step="0.01" required
									value="<%=h(p.getPrecioVenta())%>">
							</div>
							<div class="mb-3">
								<label for="observaciones" class="form-label">Observaciones
									de preparación (opcional)</label>
								<textarea class="form-control" id="observaciones"
									name="observaciones" rows="2" maxlength="500"><%=h(p.getObservacionesPreparacion())%></textarea>
							</div>
							<div class="d-flex flex-wrap gap-2">
								<button class="btn btn-marca" type="submit"><%=editar ? "Guardar cambios" : "Registrar producto"%></button>
								<a class="btn btn-outline-secondary" href="<%=h(url)%>"><%=editar ? "Cancelar" : "Limpiar"%></a>
							</div>
						</form>
					</section>
					<section class="panel-card mantenimiento-panel">
						<h3 class="panel-titulo">
							Productos registrados <span class="text-muted fs-6">(<%=productos.size()%>)
							</span>
						</h3>
						<form class="row g-2 mb-3" method="get" action="<%=h(url)%>">
							<div class="col-md">
								<label for="q" class="visually-hidden">Buscar</label><input
									class="form-control" name="q" id="q"
									placeholder="Código, nombre o categoría" maxlength="120"
									value="<%=h(request.getAttribute("q"))%>">
							</div>
							<div class="col-md-4">
								<label for="filtroEstado" class="visually-hidden">Estado</label><select
									class="form-select" name="filtroEstado" id="filtroEstado">
									<option value="">Todos los estados</option>
									<option value="A" <%="A".equals(filtro) ? "selected" : ""%>>Activos</option>
									<option value="I" <%="I".equals(filtro) ? "selected" : ""%>>Inactivos</option>
								</select>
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
										<th>Código</th>
										<th>Producto</th>
										<th>Categoría</th>
										<th>Precio (S/)</th>
										<th>Estado</th>
										<th>Acciones</th>
									</tr>
								</thead>
								<tbody>
									<%
									if (productos.isEmpty()) {
									%><tr>
										<td colspan="6" class="text-center py-4">No se
											encontraron productos.</td>
									</tr>
									<%
									}
									%>
									<%
									for (Producto item : productos) {
										boolean activo = "A".equals(item.getEstadoProducto());
									%>
									<tr>
										<td><%=h(item.getCodigoProducto())%></td>
										<td><strong><%=h(item.getNombreProducto())%></strong>
										<div class="text-muted small"><%=h(item.getDescripcionProducto())%></div></td>
										<td><%=h(item.getNombreCategoria())%></td>
										<td class="text-nowrap"><%=h(item.getPrecioVenta())%></td>
										<td><span
											class="badge <%=activo ? "text-bg-success" : "text-bg-secondary"%>"><%=activo ? "Activo" : "Inactivo"%></span></td>
										<td><div class="d-flex flex-wrap gap-1">
												<a class="btn btn-sm btn-outline-secondary"
													href="<%=h(url)%>?accion=editar&amp;id=<%=item.getIdProducto()%>">Editar</a>
												<form method="post" action="<%=h(url)%>"
													onsubmit="return confirm('¿Confirma cambiar el estado del producto?');">
													<input type="hidden" name="csrf" value="<%=csrf%>"><input
														type="hidden" name="accion" value="estado"> <input
														type="hidden" name="id" value="<%=item.getIdProducto()%>"><input
														type="hidden" name="estado" value="<%=activo ? "I" : "A"%>">
													<button
														class="btn btn-sm <%=activo ? "btn-outline-danger" : "btn-outline-success"%>"
														type="submit"><%=activo ? "Desactivar" : "Reactivar"%></button>
												</form>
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