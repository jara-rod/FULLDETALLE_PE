<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ page import="java.util.List,interfaces.PedidoDAO"%>
<%!private String h(Object v) {
		return v == null
				? ""
				: v.toString().replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")
						.replace("'", "&#39;");
	}%>
<%
List<PedidoDAO.Opcion> clientes = (List<PedidoDAO.Opcion>) request.getAttribute("clientes");
List<PedidoDAO.Producto> productos = (List<PedidoDAO.Producto>) request.getAttribute("productos");
boolean admin = "ADMINISTRADOR".equals(session.getAttribute("rol"));
String url = request.getContextPath() + "/registrar-pedido";
String csrf = h(session.getAttribute("csrfPedidos"));
%>
<!DOCTYPE html>
<html lang="es">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>FULLDETALLE.PE | Registro de pedidos</title>
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/assets/vendor/bootstrap/css/bootstrap.min.css">
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/assets/css/dashboard.css?v=3">
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/assets/css/mantenimientos.css?v=1">
<style>
.pedido-total {
	background: #f3e9ed;
	border-radius: 10px;
	padding: 20px;
	display: flex;
	justify-content: space-between;
	align-items: center;
	margin: 16px 0;
	color: #713d50
}

.pedido-total strong {
	font-size: 1.8rem
}

.pedido-form label {
	font-size: 13px;
	font-weight: 600;
	margin-bottom: 5px
}

.pedido-form .cantidad {
	min-width: 85px;
	width: 100px
}

.pedido-form .producto {
	min-width: 210px
}

.pedido-form .subtotal, .pedido-form .precio {
	white-space: nowrap
}

.pedido-form .tabla-dashboard td {
	vertical-align: middle
}

.pasos-pedido {
	display: flex;
	gap: 12px;
	flex-wrap: wrap;
	margin-bottom: 20px
}

.pasos-pedido span {
	background: #f3e9ed;
	color: #713d50;
	padding: 8px 12px;
	border-radius: 8px;
	font-size: 13px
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
					<h2>Registro de pedidos</h2>
					<p>Genera pedidos de arreglos florales y regalos con su detalle
						comercial.</p>
				</div>
				<div class="pasos-pedido">
					<span>01. Cliente</span><span>02. Productos</span><span>03.
						Registrar pedido</span>
					<%
					if (admin) {
					%><span>04. Confirmar pago</span>
					<%
					}
					%>
				</div>
				<%
				if (request.getAttribute("mensaje") != null) {
				%><div
					class="alert alert-success"><%=h(request.getAttribute("mensaje"))%></div>
				<%
				}
				%>
				<%
				if (request.getAttribute("error") != null) {
				%><div
					class="alert alert-danger"><%=h(request.getAttribute("error"))%></div>
				<%
				}
				%>
				<form class="pedido-form" id="formPedido" method="post"
					action="<%=h(url)%>">
					<input type="hidden" name="csrf" value="<%=csrf%>"><input
						type="hidden" name="accion" value="registrar">
					<section class="panel-card mantenimiento-panel mb-3">
						<h3 class="panel-titulo">Datos del cliente</h3>
						<div class="row g-3">
							<div class="col-12">
								<label for="cliente">Cliente</label><select class="form-select"
									id="cliente" name="cliente" required><option value="">Seleccione
										un cliente...</option>
									<%
									for (PedidoDAO.Opcion c : clientes) {
									%><option
										value="<%=c.id()%>"><%=h(c.nombre())%></option>
									<%
									}
									%></select>
							</div>
							<div class="col-md-6">
								<label for="dedicatoria">Dedicatoria (opcional)</label>
								<textarea class="form-control" id="dedicatoria"
									name="dedicatoria" rows="2" maxlength="500"></textarea>
							</div>
							<div class="col-md-6">
								<label for="observaciones">Observaciones (opcional)</label>
								<textarea class="form-control" id="observaciones"
									name="observaciones" rows="2" maxlength="500"></textarea>
							</div>
						</div>
					</section>
					<section class="panel-card mantenimiento-panel mb-3">
						<div
							class="d-flex justify-content-between align-items-center flex-wrap gap-2 mb-3">
							<h3 class="panel-titulo mb-0">Detalle del pedido</h3>
							<button type="button" class="btn btn-outline-secondary"
								id="agregar">+ Agregar producto</button>
						</div>
						<div class="table-responsive">
							<table class="table tabla-dashboard align-middle">
								<thead>
									<tr>
										<th>Producto</th>
										<th>Cantidad</th>
										<th>Precio unitario</th>
										<th>Subtotal</th>
										<th>Acción</th>
									</tr>
								</thead>
								<tbody id="detalle"></tbody>
							</table>
						</div>
						<template id="filaModelo">
							<tr>
								<td><select class="form-select producto" name="producto"
									required><option value="">Seleccione
											producto...</option>
										<%
										for (PedidoDAO.Producto p : productos) {
										%><option
											value="<%=p.id()%>"
											data-precio="<%=h(p.precio().toPlainString())%>"><%=h(p.nombre())%></option>
										<%
										}
										%></select></td>
								<td><input class="form-control cantidad" name="cantidad"
									type="number" min="1" max="9999" step="1" value="1" required></td>
								<td class="precio">S/ 0.00</td>
								<td class="subtotal">S/ 0.00</td>
								<td><button type="button"
										class="btn btn-sm btn-outline-danger quitar">Quitar</button></td>
							</tr>
						</template>
						<div class="pedido-total">
							<span>Total referencial del pedido</span><strong id="total">S/
								0.00</strong>
						</div>
						<p class="small text-muted">El servidor vuelve a consultar los
							precios vigentes. El pedido se registra como pendiente de pago;
							no descuenta insumos hasta la etapa de producción.</p>
						<button type="submit" class="btn btn-marca"
							<%=clientes.isEmpty() || productos.isEmpty() ? "disabled" : ""%>>Registrar
							pedido</button>
						<a class="btn btn-outline-secondary" href="<%=h(url)%>">Limpiar</a>
						<%
						if (clientes.isEmpty() || productos.isEmpty()) {
						%><p
							class="text-danger mt-2">Registre clientes y productos
							activos antes de continuar.</p>
						<%
						}
						%>
					</section>
				</form>
				<%
				if (admin) {
					List<PedidoDAO.Pendiente> pendientes = (List<PedidoDAO.Pendiente>) request.getAttribute("pendientes");
					List<PedidoDAO.Opcion> metodos = (List<PedidoDAO.Opcion>) request.getAttribute("metodos");
				%>
				<section class="panel-card mantenimiento-panel mb-3">
					<h3 class="panel-titulo">Confirmación manual de pagos</h3>
					<p class="small text-muted">Solo administrador. Verifique la
						recepción efectiva del pago por un medio externo antes de
						confirmarlo. Esta pantalla no realiza cobros.</p>
					<%
					if (pendientes.isEmpty()) {
					%><p class="text-muted">No hay
						pedidos pendientes sin pago registrado.</p>
					<%
					} else {
					%>
					<form method="post" action="<%=h(url)%>"
						class="pedido-form row g-3 align-items-end" id="formPago">
						<input type="hidden" name="accion" value="pago"><input
							type="hidden" name="csrf" value="<%=csrf%>">
						<div class="col-12">
							<label for="pedido">Pedido pendiente</label><select
								class="form-select" name="pedido" id="pedido" required><option
									value="">Seleccione pedido...</option>
								<%
								for (PedidoDAO.Pendiente p : pendientes) {
								%><option
									value="<%=p.id()%>"
									data-total="<%=h(p.total().toPlainString())%>"><%=h(p.numero())%>
									|
									<%=h(p.cliente())%> | S/
									<%=h(p.total())%></option>
								<%
								}
								%></select>
						</div>
						<div class="col-md-4">
							<label for="metodo">Método de pago</label><select
								class="form-select" name="metodo" id="metodo" required><option
									value="">Seleccione...</option>
								<%
								for (PedidoDAO.Opcion m : metodos) {
								%><option value="<%=m.id()%>"><%=h(m.nombre())%></option>
								<%
								}
								%></select>
						</div>
						<div class="col-md-4">
							<label for="operacion">Código de operación</label><input
								class="form-control" id="operacion" name="operacion"
								maxlength="40" required>
						</div>
						<div class="col-md-4">
							<label for="monto">Importe recibido (S/)</label><input
								class="form-control" id="monto" name="monto" type="number"
								min="0.01" max="99999999.99" step="0.01" required>
						</div>
						<div class="col-12">
							<p class="small text-muted mb-2" id="montoEsperado"></p>
							<label class="form-check"><input class="form-check-input"
								type="checkbox" name="verificado" value="si" required>
								Confirmo que verifiqué el pago recibido.</label>
						</div>
						<div class="col-12">
							<button class="btn btn-marca" type="submit">Confirmar
								pago</button>
						</div>
					</form>
					<%
					}
					%>
				</section>
				<%
				}
				%>
			</main>
			<jsp:include page="/WEB-INF/vistas/componentes/pie.jsp" />
		</div>
	</div>
	<script
		src="${pageContext.request.contextPath}/assets/vendor/bootstrap/js/bootstrap.bundle.min.js"></script>
	<script src="${pageContext.request.contextPath}/assets/js/dashboard.js"></script>
	<script>
(function(){
const detalle=document.getElementById('detalle'), modelo=document.getElementById('filaModelo');
function calcular(){let total=0;for(const fila of detalle.rows){const sel=fila.querySelector('.producto'), p=Math.round(Number(sel.selectedOptions[0]?.dataset.precio||0)*100), n=Number(fila.querySelector('.cantidad').value||0), sub=p*n;fila.querySelector('.precio').textContent='S/ '+(p/100).toFixed(2);fila.querySelector('.subtotal').textContent='S/ '+(sub/100).toFixed(2);total+=sub;}document.getElementById('total').textContent='S/ '+(total/100).toFixed(2);}
function agregar(){if(detalle.rows.length>=50)return;detalle.appendChild(modelo.content.cloneNode(true));calcular();}
document.getElementById('agregar').addEventListener('click',agregar);
detalle.addEventListener('input',calcular);detalle.addEventListener('change',calcular);
detalle.addEventListener('click',e=>{if(e.target.closest('.quitar')){if(detalle.rows.length>1)e.target.closest('tr').remove();else{detalle.rows[0].querySelector('.producto').value='';detalle.rows[0].querySelector('.cantidad').value='1';}calcular();}});
agregar();
const pedido=document.getElementById('pedido');if(pedido)pedido.addEventListener('change',()=>{const total=pedido.selectedOptions[0]?.dataset.total;document.getElementById('montoEsperado').textContent=total?'Importe esperado: S/ '+total:'';});
})();
</script>
</body>
</html>