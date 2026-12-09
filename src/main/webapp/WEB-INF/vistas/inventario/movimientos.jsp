<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ page
	import="java.util.List,java.math.BigDecimal,interfaces.MovimientoInventarioDAO"%>
<%!private String h(Object v) {
		return v == null
				? ""
				: v.toString().replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")
						.replace("'", "&#39;");
	}
	private String n(BigDecimal v) {
		return v.stripTrailingZeros().toPlainString();
	}%>
<%
List<MovimientoInventarioDAO.Insumo> insumos = (List<MovimientoInventarioDAO.Insumo>) request.getAttribute("insumos");
List<MovimientoInventarioDAO.Movimiento> historial = (List<MovimientoInventarioDAO.Movimiento>) request
		.getAttribute("historial");
String url = request.getContextPath() + "/movimientos-inventario";
int filtro = (Integer) request.getAttribute("filtro");
%>
<!DOCTYPE html>
<html lang="es">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width,initial-scale=1">
<title>FULLDETALLE.PE | Inventario</title>
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/assets/vendor/bootstrap/css/bootstrap.min.css">
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/assets/css/dashboard.css?v=3">
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/assets/css/mantenimientos.css?v=1">
<style>
.saldo-inventario {
	background: #f3e9ed;
	border-radius: 10px;
	padding: 14px;
	color: #713d50
}

.saldo-inventario strong {
	display: block;
	font-size: 1.5rem
}

.mov-motivo {
	min-width: 150px;
	overflow-wrap: anywhere
}

.mov-layout {
	grid-template-columns: minmax(290px, 1fr) minmax(0, 2fr)
}

@media ( max-width :1400px) {
	.mov-layout {
		grid-template-columns: 1fr
	}
}
</style>
</head>
<body class="dashboard-body">
	<div class="dashboard-layout">
		<jsp:include page="/WEB-INF/vistas/componentes/menu.jsp" /><div
			class="sidebar-overlay" id="sidebarOverlay" aria-hidden="true"></div>
		<div class="dashboard-main"><jsp:include
				page="/WEB-INF/vistas/componentes/cabecera.jsp" />
			<main class="dashboard-contenido">
				<div class="dashboard-encabezado">
					<h2>Movimientos de inventario</h2>
					<p>Repón existencias, registra consumos y regulariza saldos
						físicos con trazabilidad.</p>
				</div>
				<%
				if (request.getAttribute("mensaje") != null) {
				%><div
					class="alert alert-success"><%=h(request.getAttribute("mensaje"))%></div>
				<%
				}
				if (request.getAttribute("error") != null) {
				%><div
					class="alert alert-danger"><%=h(request.getAttribute("error"))%></div>
				<%
				}
				%>
				<div class="catalogo-layout mov-layout">
					<section class="panel-card mantenimiento-panel">
						<h3 class="panel-titulo">Nuevo movimiento</h3>
						<form method="post" action="<%=h(url)%>" id="formMovimiento"
							onsubmit="return confirm('¿Confirma registrar este movimiento de inventario?');">
							<input type="hidden" name="csrf"
								value="<%=h(session.getAttribute("csrfMovimientos"))%>">
							<div class="mb-3">
								<label class="form-label" for="insumo">Insumo activo</label><select
									class="form-select" id="insumo" name="insumo" required><option
										value="">Seleccione...</option>
									<%
									for (var i : insumos) {
									%><option value="<%=i.id()%>"
										data-saldo="<%=n(i.saldo())%>"
										<%=String.valueOf(i.id()).equals(request.getParameter("insumo")) ? "selected" : ""%>><%=h(i.codigo() + " — " + i.nombre() + " (" + i.unidad() + ")")%></option>
									<%
									}
									%></select>
							</div>
							<div class="mb-3">
								<label class="form-label" for="operacion">Tipo de
									movimiento</label><select class="form-select" id="operacion"
									name="operacion"><option value="ENTRADA">Entrada
										/ Reposición</option>
									<option value="SALIDA"
										<%="SALIDA".equals(request.getParameter("operacion")) ? "selected" : ""%>>Salida
										/ Consumo</option>
									<option value="AJUSTE"
										<%="AJUSTE".equals(request.getParameter("operacion")) ? "selected" : ""%>>Ajuste
										a saldo físico</option></select>
							</div>
							<div class="mb-3">
								<label class="form-label" for="cantidad" id="cantidadLabel">Cantidad</label><input
									class="form-control" type="number" step="0.001" min="0"
									max="999999999.999" id="cantidad" name="cantidad" required
									value="<%=h(request.getParameter("cantidad"))%>"><small
									id="ayuda" class="text-muted">Cantidad a sumar al
									saldo.</small>
							</div>
							<div class="mb-3">
								<label class="form-label" for="motivo">Motivo
									obligatorio</label>
								<textarea class="form-control" name="motivo" id="motivo"
									maxlength="230" rows="3" required
									placeholder="Ej. Reposición de materiales"><%=h(request.getParameter("motivo"))%></textarea>
							</div>
							<div class="row g-2 mb-3">
								<div class="col-6">
									<div class="saldo-inventario">
										Stock actual<strong id="actual">—</strong>
									</div>
								</div>
								<div class="col-6">
									<div class="saldo-inventario">
										Saldo previsto<strong id="previsto">—</strong>
									</div>
								</div>
							</div>
							<p class="small text-danger" id="aviso" role="status"></p>
							<div class="d-flex flex-wrap gap-2">
								<button id="guardar" class="btn btn-marca" type="submit">Registrar
									movimiento</button>
								<a class="btn btn-outline-secondary" href="<%=h(url)%>">Limpiar</a>
							</div>
							<small class="d-block mt-3 text-muted">El servidor
								recalcula el saldo antes de guardar. Los movimientos manuales no
								generan órdenes de compra ni tickets.</small>
						</form>
					</section>
					<section class="panel-card mantenimiento-panel">
						<h3 class="panel-titulo">Historial de movimientos</h3>
						<form method="get" action="<%=h(url)%>" class="row g-2 mb-3">
							<div class="col">
								<label class="visually-hidden" for="filtro">Insumo</label><select
									class="form-select" id="filtro" name="filtro"><option
										value="0">Todos los insumos</option>
									<%
									for (var i : insumos) {
									%><option value="<%=i.id()%>"
										<%=filtro == i.id() ? "selected" : ""%>><%=h(i.codigo() + " — " + i.nombre())%></option>
									<%
									}
									%></select>
							</div>
							<div class="col-auto">
								<button class="btn btn-marca">Consultar</button>
							</div>
							<div class="col-auto">
								<a class="btn btn-outline-secondary" href="<%=h(url)%>">Todos</a>
							</div>
						</form>
						<p class="small text-muted">Últimos 200 movimientos. Se
							incluyen saldos iniciales y movimientos de compra o producción,
							si existen.</p>
						<div class="table-responsive">
							<table class="table tabla-dashboard align-middle">
								<thead>
									<tr>
										<th>Fecha</th>
										<th>Insumo</th>
										<th>Tipo</th>
										<th>Cantidad</th>
										<th>Motivo</th>
									</tr>
								</thead>
								<tbody>
									<%
									if (historial.isEmpty()) {
									%><tr>
										<td colspan="5" class="text-center py-4">No existen
											movimientos.</td>
									</tr>
									<%
									}
									for (var m : historial) {
									boolean entrada = m.tipo().endsWith("ENTRADA");
									%><tr>
										<td><%=h(m.fecha())%></td>
										<td><strong><%=h(m.nombre())%></strong><br>
										<small><%=h(m.codigo())%></small></td>
										<td><span
											class="badge <%=entrada ? "text-bg-success" : "text-bg-warning"%>"><%=h(m.tipo().replace('_', ' '))%></span></td>
										<td class="text-nowrap"><%=entrada ? "+" : "-"%><%=n(m.cantidad())%></td>
										<td class="mov-motivo"><%=h(m.motivo())%></td>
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
			<jsp:include page="/WEB-INF/vistas/componentes/pie.jsp" /></div>
	</div>
	<script
		src="${pageContext.request.contextPath}/assets/vendor/bootstrap/js/bootstrap.bundle.min.js"></script>
	<script src="${pageContext.request.contextPath}/assets/js/dashboard.js"></script>
	<script>(function(){const i=document.getElementById('insumo'),o=document.getElementById('operacion'),c=document.getElementById('cantidad'),g=document.getElementById('guardar'),a=document.getElementById('actual'),p=document.getElementById('previsto'),v=document.getElementById('aviso');const fmt=n=>n.toLocaleString('es-PE',{maximumFractionDigits:3});function calcular(){const ajuste=o.value==='AJUSTE';document.getElementById('cantidadLabel').textContent=ajuste?'Saldo físico contado':'Cantidad';document.getElementById('ayuda').textContent=ajuste?'El sistema registra la diferencia frente al saldo actual.':o.value==='SALIDA'?'Cantidad a descontar del saldo.':'Cantidad a sumar al saldo.';c.min=ajuste?'0':'0.001';const existe=i.value!=='';const saldo=Number(i.selectedOptions[0]?.dataset.saldo||0),n=Number(c.value),nuevo=ajuste?n:o.value==='SALIDA'?saldo-n:saldo+n;const valido=existe&&c.value!==''&&c.validity.valid&&nuevo>=0&&(!ajuste||Math.abs(nuevo-saldo)>0.0000001);a.textContent=existe?fmt(saldo):'—';p.textContent=existe&&c.value!==''?fmt(nuevo):'—';v.textContent=existe&&c.value!==''&&nuevo<0?'Stock insuficiente.':existe&&ajuste&&c.value!==''&&Math.abs(nuevo-saldo)<0.0000001?'No se requiere ajuste.':'';g.disabled=!valido;}for(const e of [i,o,c]){e.addEventListener('change',calcular);e.addEventListener('input',calcular);}calcular();})();</script>
</body>
</html>