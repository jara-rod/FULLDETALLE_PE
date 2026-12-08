<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ page import="java.util.List,interfaces.ConsultaDAO"%>
<%!private String h(Object v) {
		return v == null ? ""
				: v.toString().replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")
						.replace("'", "&#39;");
	}%>
<%
String modo = (String) request.getAttribute("modo");
boolean stock = "stock-insumos".equals(modo), pedidos = "consultar-pedidos".equals(modo);
boolean reporte = Boolean.TRUE.equals(request.getAttribute("reporte"));
List<String> columnas = (List<String>) request.getAttribute("columnas");
List<String> estados = (List<String>) request.getAttribute("estados");
ConsultaDAO.Resultado resultado = (ConsultaDAO.Resultado) request.getAttribute("resultado");
String url = request.getContextPath() + "/" + modo;
long alertas = resultado.filas().stream().filter(ConsultaDAO.Fila::alerta).count();
%>
<!DOCTYPE html>
<html lang="es">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>FULLDETALLE.PE | <%=h(request.getAttribute("tituloPagina"))%></title>
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/assets/vendor/bootstrap/css/bootstrap.min.css">
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/assets/css/dashboard.css?v=3">
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/assets/css/mantenimientos.css?v=1">
<style>
.resumen-consulta {
	display: grid;
	grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
	gap: 16px;
	margin-bottom: 20px
}

.resumen-consulta strong {
	display: block;
	font-size: 1.6rem;
	color: #713d50;
	margin-top: 7px
}

.filtros-consulta label {
	font-size: 13px;
	font-weight: 600;
	margin-bottom: 5px
}

@media print {
	.sidebar, .sidebar-overlay, .dashboard-header, .dashboard-footer,
		.filtros-consulta, .no-imprimir {
		display: none !important
	}
	.dashboard-main, .dashboard-contenido {
		margin: 0 !important;
		width: 100% !important;
		padding: 0 !important
	}
	.dashboard-layout {
		display: block !important
	}
	.panel-card {
		box-shadow: none !important
	}
	.dashboard-body {
		background: white !important
	}
}
</style>
</head>
<body class="dashboard-body">
	<div class="dashboard-layout">
		<jsp:include page="/WEB-INF/vistas/componentes/menu.jsp" />
		<div class="sidebar-overlay" id="sidebarOverlay" aria-hidden="true"></div>
		<div class="dashboard-main">
			<jsp:include page="/WEB-INF/vistas/componentes/cabecera.jsp" />
			<main class="dashboard-contenido">
				<div class="dashboard-encabezado">
					<h2><%=h(request.getAttribute("tituloPagina"))%></h2>
					<p><%=h(request.getAttribute("subtitulo"))%></p>
				</div>
				<section
					class="panel-card mantenimiento-panel mb-3 filtros-consulta">
					<h3 class="panel-titulo">Filtros de búsqueda</h3>
					<form method="get" action="<%=h(url)%>"
						class="row g-3 align-items-end">
						<%
						if (stock || pedidos) {
						%>
						<div class="col-md">
							<label for="q">Buscar</label><input class="form-control" id="q"
								name="q" maxlength="120"
								value="<%=h(request.getAttribute("q"))%>"
								placeholder="<%=stock ? "Código, nombre o unidad" : "Pedido, cliente o DNI"%>">
						</div>
						<%
						}
						if (!stock) {
						%>
						<div class="col-md">
							<label for="desde">Desde</label><input class="form-control"
								type="date" id="desde" name="desde" required
								value="<%=h(request.getAttribute("desde"))%>">
						</div>
						<div class="col-md">
							<label for="hasta">Hasta</label><input class="form-control"
								type="date" id="hasta" name="hasta" required
								value="<%=h(request.getAttribute("hasta"))%>">
						</div>
						<%
						}
						if (pedidos) {
						%>
						<div class="col-md">
							<label for="estado">Estado</label><select class="form-select"
								id="estado" name="estado"><option value="">Todos</option>
								<%
								for (String e : estados) {
								%><option value="<%=h(e)%>"
									<%=e.equals(request.getAttribute("estado")) ? "selected" : ""%>><%=h(e.replace('_', ' '))%></option>
								<%
								}
								%>
							</select>
						</div>
						<%
						}
						if (stock) {
						%>
						<div class="col-md">
							<label for="critico">Situación</label><select class="form-select"
								id="critico" name="critico"><option value="0">Todos
									los activos</option>
								<option value="1"
									<%=Boolean.TRUE.equals(request.getAttribute("critico")) ? "selected" : ""%>>Requiere
									reposición</option></select>
						</div>
						<%
						}
						%>
						<div class="col-auto d-flex gap-2">
							<button class="btn btn-marca">Consultar</button>
							<a href="<%=h(url)%>" class="btn btn-outline-secondary">Limpiar</a>
						</div>
					</form>
				</section>
				<%
				if (!stock) {
				%><p class="small text-muted">
					Periodo:
					<%=h(request.getAttribute("desde"))%>
					al
					<%=h(request.getAttribute("hasta"))%></p>
				<%
				}
				%>
				<div class="resumen-consulta">
					<div class="panel-card">
						<span class="text-muted">Registros encontrados</span><strong><%=resultado.filas().size()%></strong>
					</div>
					<%
					if (stock) {
					%><div class="panel-card">
						<span class="text-muted">Requieren reposición</span><strong
							class="text-danger"><%=alertas%></strong>
					</div>
					<%
					} else {
					%><div class="panel-card">
						<span class="text-muted"><%=pedidos ? "Importe de pedidos listados (no equivale a ventas)" : "Importe de ventas confirmadas"%></span><strong>S/
							<%=h(resultado.total().setScale(2))%></strong>
					</div>
					<%
					}
					%>
				</div>
				<section class="panel-card mantenimiento-panel">
					<div
						class="d-flex justify-content-between align-items-center flex-wrap gap-2 mb-3">
						<h3 class="panel-titulo mb-0">Resultados</h3>
						<%
						if (reporte) {
						%><button type="button"
							class="btn btn-outline-secondary no-imprimir"
							onclick="window.print()">Imprimir / Guardar PDF</button>
						<%
						}
						%>
					</div>
					<div class="table-responsive">
						<table class="table tabla-dashboard align-middle">
							<thead>
								<tr>
									<%
									for (String col : columnas) {
									%><th><%=h(col)%></th>
									<%
									}
									%>
								</tr>
							</thead>
							<tbody>
								<%
								if (resultado.filas().isEmpty()) {
								%><tr>
									<td colspan="<%=columnas.size()%>"
										class="text-center text-muted py-4">No existen registros
										para los filtros seleccionados.</td>
								</tr>
								<%
								}
								%>
								<%
								for (ConsultaDAO.Fila fila : resultado.filas()) {
								%><tr>
									<%
									for (int i = 0; i < fila.celdas().size(); i++) {
									%><td>
										<%
										if (stock && i == fila.celdas().size() - 1) {
										%><span
										class="badge <%=fila.alerta() ? "text-bg-danger" : "text-bg-success"%>"><%=h(fila.celdas().get(i))%></span>
										<%
										} else {
										%><%=h(fila.celdas().get(i))%>
										<%
										}
										%>
									</td>
									<%
									}
									%>
								</tr>
								<%
								}
								%>
							</tbody>
						</table>
					</div>
				</section>
			</main>
			<jsp:include page="/WEB-INF/vistas/componentes/pie.jsp" />
		</div>
	</div>
	<script
		src="${pageContext.request.contextPath}/assets/vendor/bootstrap/js/bootstrap.bundle.min.js"></script>
	<script src="${pageContext.request.contextPath}/assets/js/dashboard.js"></script>
</body>
</html>