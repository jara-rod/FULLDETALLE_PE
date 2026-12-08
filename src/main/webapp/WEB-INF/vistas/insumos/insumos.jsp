<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ page import="java.util.List,java.math.BigDecimal,entidades.Insumo"%>
<%!private String cantidad(BigDecimal v) {
		return v == null ? "" : v.stripTrailingZeros().toPlainString();
	}

	private String h(Object v) {
		return v == null ? ""
				: v.toString().replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")
						.replace("'", "&#39;");
	}%>
<%
Insumo p = (Insumo) request.getAttribute("insumo");
if (p == null)
	p = new Insumo();
boolean editar = p.getIdInsumo() > 0;
List<Insumo> insumos = (List<Insumo>) request.getAttribute("insumos");
String url = request.getContextPath() + "/insumos";
String filtro = (String) request.getAttribute("filtroEstado");
String csrf = h(session.getAttribute("csrfInsumos"));
%>
<!DOCTYPE html>
<html lang="es">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>FULLDETALLE.PE | Insumos</title>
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
					<h2>Catálogo de insumos</h2>
					<p>Registra y administra los materiales utilizados en la
						producción.</p>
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
						<h3 class="panel-titulo"><%=editar ? "Editar insumo" : "Nuevo insumo"%></h3>
						<form method="post" action="<%=h(url)%>">
							<input type="hidden" name="csrf" value="<%=csrf%>"> <input
								type="hidden" name="accion"
								value="<%=editar ? "actualizar" : "registrar"%>"> <input
								type="hidden" name="id" value="<%=p.getIdInsumo()%>">
							<div class="mb-3">
								<label for="codigo" class="form-label">Código</label> <input
									class="form-control" id="codigo" name="codigo" maxlength="15"
									required value="<%=h(p.getCodigoInsumo())%>">
							</div>
							<div class="mb-3">
								<label for="nombre" class="form-label">Nombre</label> <input
									class="form-control" id="nombre" name="nombre" maxlength="120"
									required value="<%=h(p.getNombreInsumo())%>">
							</div>
							<div class="mb-3">
								<label for="unidad" class="form-label">Unidad de medida</label>
								<input class="form-control" id="unidad" name="unidad"
									maxlength="30" required placeholder="Ej. Unidad, metro, rollo"
									value="<%=h(p.getUnidadMedida())%>">
							</div>
							<div class="mb-3">
								<label for="minimo" class="form-label">Stock mínimo</label> <input
									class="form-control" id="minimo" name="minimo" type="number"
									min="0" max="999999999.999" step="0.001" required
									value="<%=cantidad(p.getStockMinimo())%>"> <small
									class="text-muted">Cantidad que activa la alerta de
									reposición.</small>
							</div>
							<%
							if (!editar) {
							%>
							<div class="mb-3">
								<label for="inicial" class="form-label">Stock inicial
									(opcional)</label> <input class="form-control" id="inicial"
									name="inicial" type="number" min="0" max="999999999.999"
									step="0.001" value="<%=cantidad(p.getStockInicial())%>">
								<small class="text-muted">Existencias físicas al
									registrar. Genera un movimiento de entrada.</small>
							</div>
							<%
							} else {
							%>
							<p class="small text-muted">Las existencias se modifican
								mediante movimientos de inventario.</p>
							<%
							}
							%>
							<div class="d-flex flex-wrap gap-2">
								<button class="btn btn-marca" type="submit"><%=editar ? "Guardar cambios" : "Registrar insumo"%></button>
								<a class="btn btn-outline-secondary" href="<%=h(url)%>"><%=editar ? "Cancelar" : "Limpiar"%></a>
							</div>
						</form>
					</section>
					<section class="panel-card mantenimiento-panel">
						<h3 class="panel-titulo">
							Insumos registrados <span class="text-muted fs-6">(<%=insumos.size()%>)
							</span>
						</h3>
						<form class="row g-2 mb-3" method="get" action="<%=h(url)%>">
							<div class="col-md">
								<label for="q" class="visually-hidden">Buscar</label><input
									class="form-control" name="q" id="q"
									placeholder="Código, nombre o unidad" maxlength="120"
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
										<th>Insumo</th>
										<th>Unidad</th>
										<th>Stock mínimo</th>
										<th>Stock actual</th>
										<th>Estado</th>
										<th>Acciones</th>
									</tr>
								</thead>
								<tbody>
									<%
									if (insumos.isEmpty()) {
									%><tr>
										<td colspan="7" class="text-center py-4">No se
											encontraron insumos.</td>
									</tr>
									<%
									}
									%>
									<%
									for (Insumo item : insumos) {
										boolean activo = "A".equals(item.getEstadoInsumo());
									%>
									<tr>
										<td><%=h(item.getCodigoInsumo())%></td>
										<td><strong><%=h(item.getNombreInsumo())%></strong></td>
										<td><%=h(item.getUnidadMedida())%></td>
										<td class="text-nowrap"><%=cantidad(item.getStockMinimo())%></td>
										<td class="text-nowrap"><%=cantidad(item.getStockActual())%></td>
										<td><span
											class="badge <%=activo ? "text-bg-success" : "text-bg-secondary"%>"><%=activo ? "Activo" : "Inactivo"%></span></td>
										<td><div class="d-flex flex-wrap gap-1">
												<a class="btn btn-sm btn-outline-secondary"
													href="<%=h(url)%>?accion=editar&amp;id=<%=item.getIdInsumo()%>">Editar</a>
												<form method="post" action="<%=h(url)%>"
													onsubmit="return confirm('¿Confirma cambiar el estado del insumo?');">
													<input type="hidden" name="csrf" value="<%=csrf%>"><input
														type="hidden" name="accion" value="estado"> <input
														type="hidden" name="id" value="<%=item.getIdInsumo()%>"><input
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