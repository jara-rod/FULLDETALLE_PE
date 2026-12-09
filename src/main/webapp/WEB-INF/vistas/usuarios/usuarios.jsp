<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ page import="java.util.List,interfaces.AdminUsuarioDAO"%>
<%!private String h(Object v) {
		return v == null
				? ""
				: v.toString().replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")
						.replace("'", "&#39;");
	}%>
<%
List<AdminUsuarioDAO.Cuenta> cuentas = (List<AdminUsuarioDAO.Cuenta>) request.getAttribute("cuentas");
List<AdminUsuarioDAO.Empleado> empleados = (List<AdminUsuarioDAO.Empleado>) request.getAttribute("empleados");
AdminUsuarioDAO.Cuenta c = (AdminUsuarioDAO.Cuenta) request.getAttribute("cuenta");
boolean editar = "editar".equals(request.getAttribute("modo")),
		reset = "restablecer".equals(request.getAttribute("modo"));
int actor = Integer.parseInt(session.getAttribute("idUsuario").toString());
boolean propia = c != null && c.id() == actor;
String url = request.getContextPath() + "/usuarios", rol = c == null ? "VENDEDOR" : c.rol(),
		estado = c == null ? "A" : c.estado();
%>
<!DOCTYPE html>
<html lang="es">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width,initial-scale=1">
<title>FULLDETALLE.PE | Usuarios</title>
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/assets/vendor/bootstrap/css/bootstrap.min.css">
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/assets/css/dashboard.css?v=3">
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/assets/css/mantenimientos.css?v=1">
<style>
.cuenta-nota {
	background: #f3e9ed;
	border-radius: 8px;
	padding: 12px;
	font-size: 13px;
	color: #713d50
}

.usuario-correo {
	overflow-wrap: anywhere;
	min-width: 140px
}

.usuario-layout {
	grid-template-columns: minmax(290px, 1fr) minmax(0, 2fr)
}

@media ( max-width :1400px) {
	.usuario-layout {
		grid-template-columns: 1fr
	}
}
</style>
</head>
<body class="dashboard-body">
	<div class="dashboard-layout"><jsp:include
			page="/WEB-INF/vistas/componentes/menu.jsp" /><div
			class="sidebar-overlay" id="sidebarOverlay" aria-hidden="true"></div>
		<div class="dashboard-main"><jsp:include
				page="/WEB-INF/vistas/componentes/cabecera.jsp" />
			<main class="dashboard-contenido">
				<div class="dashboard-encabezado">
					<h2>Administración de usuarios</h2>
					<p>Gestiona las cuentas, perfiles y permisos de acceso al
						sistema.</p>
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
				<div class="catalogo-layout usuario-layout">
					<section class="panel-card mantenimiento-panel">
						<h3 class="panel-titulo"><%=reset ? "Restablecer contraseña" : editar ? "Editar usuario" : "Nuevo usuario"%></h3>
						<form method="post" action="<%=h(url)%>" autocomplete="off">
							<input type="hidden" name="csrf"
								value="<%=h(session.getAttribute("csrfUsuarios"))%>"><input
								type="hidden" name="accion"
								value="<%=reset ? "restablecer" : editar ? "editar" : "crear"%>"><input
								type="hidden" name="id" value="<%=c == null ? 0 : c.id()%>">
							<%
							if (reset) {
							%><div class="cuenta-nota mb-3">
								Cuenta: <strong><%=h(c.nombres() + " " + c.apellidos())%></strong><br><%=h(c.correo())%><br>La
								nueva clave sustituirá a la anterior. Nunca se muestra la clave
								vigente.
							</div>
							<%
							} else {
							%>
							<%
							if (!editar) {
							%><div class="mb-3">
								<label for="empleado" class="form-label">Vincular
									empleado</label><select class="form-select" id="empleado"
									name="empleado"><option value="0">Registrar
										un empleado nuevo</option>
									<%
									for (var e : empleados) {
									%><option value="<%=e.id()%>"><%=h(e.dni() + " — " + e.nombres() + " " + e.apellidos())%></option>
									<%
									}
									%></select><small class="text-muted">Si selecciona un
									empleado existente se conservarán sus datos.</small>
							</div>
							<%
							}
							%>
							<div id="datosEmpleado">
								<div class="mb-3">
									<label for="dni" class="form-label">DNI</label><input
										class="form-control" id="dni" name="dni" inputmode="numeric"
										pattern="[0-9]{8}" maxlength="8" required
										value="<%=h(c == null ? request.getParameter("dni") : c.dni())%>">
								</div>
								<div class="mb-3">
									<label for="nombres" class="form-label">Nombres</label><input
										class="form-control" id="nombres" name="nombres"
										maxlength="80" required
										value="<%=h(c == null ? request.getParameter("nombres") : c.nombres())%>">
								</div>
								<div class="mb-3">
									<label for="apellidos" class="form-label">Apellidos</label><input
										class="form-control" id="apellidos" name="apellidos"
										maxlength="80" required
										value="<%=h(c == null ? request.getParameter("apellidos") : c.apellidos())%>">
								</div>
								<div class="mb-3">
									<label for="telefono" class="form-label">Teléfono</label><input
										class="form-control" id="telefono" name="telefono" type="tel"
										maxlength="15" required
										value="<%=h(c == null ? request.getParameter("telefono") : c.telefono())%>">
								</div>
								<div class="mb-3">
									<label for="correo" class="form-label">Correo
										electrónico (acceso)</label><input class="form-control" id="correo"
										name="correo" type="email" maxlength="120" required
										value="<%=h(c == null ? request.getParameter("correo") : c.correo())%>">
								</div>
							</div>
							<div class="mb-3">
								<label for="rol" class="form-label">Perfil de acceso</label><select
									class="form-select" id="rol" name="rol"
									<%=propia ? "disabled" : ""%>><option value="VENDEDOR"
										<%="VENDEDOR".equals(rol) ? "selected" : ""%>>Vendedor</option>
									<option value="ADMINISTRADOR"
										<%="ADMINISTRADOR".equals(rol) ? "selected" : ""%>>Administrador</option></select>
								<%
								if (propia) {
								%><input type="hidden" name="rol"
									value="ADMINISTRADOR">
								<%
								}
								%>
							</div>
							<div class="mb-3">
								<label for="estado" class="form-label">Estado de la
									cuenta</label><select class="form-select" id="estado" name="estado"
									<%=propia ? "disabled" : ""%>><option value="A"
										<%="A".equals(estado) ? "selected" : ""%>>Activo</option>
									<option value="I" <%="I".equals(estado) ? "selected" : ""%>>Inactivo</option></select>
								<%
								if (propia) {
								%><input type="hidden" name="estado" value="A"><small
									class="text-muted">Su propia cuenta debe permanecer
									activa como administrador.</small>
								<%
								}
								%>
							</div>
							<%
							}
							if (!editar) {
							%>
							<div class="mb-3">
								<label for="password" class="form-label"><%=reset ? "Nueva contraseña" : "Contraseña inicial"%></label><input
									class="form-control" id="password" name="password"
									type="password" minlength="12" maxlength="128"
									autocomplete="new-password" required><small
									class="text-muted">Mínimo 12 caracteres. Comparta la
									clave por un canal seguro y solicite cambiarla.</small>
							</div>
							<div class="mb-3">
								<label for="confirmacion" class="form-label">Confirmar
									contraseña</label><input class="form-control" id="confirmacion"
									name="confirmacion" type="password" minlength="12"
									maxlength="128" autocomplete="new-password" required>
							</div>
							<%
							}
							%>
							<div class="d-flex gap-2 flex-wrap">
								<button class="btn btn-marca" type="submit"><%=reset ? "Restablecer clave" : editar ? "Guardar cambios" : "Registrar usuario"%></button>
								<a class="btn btn-outline-secondary" href="<%=h(url)%>"><%=editar || reset ? "Cancelar" : "Limpiar"%></a>
							</div>
						</form>
					</section>
					<section class="panel-card mantenimiento-panel">
						<h3 class="panel-titulo">
							Usuarios registrados (<%=cuentas.size()%>)
						</h3>
						<form method="get" action="<%=h(url)%>" class="row g-2 mb-3">
							<div class="col-md">
								<label class="visually-hidden" for="q">Buscar</label><input
									class="form-control" id="q" name="q" maxlength="120"
									placeholder="DNI, nombre o correo"
									value="<%=h(request.getParameter("q"))%>">
							</div>
							<div class="col-md-3">
								<label class="visually-hidden" for="filtroRol">Perfil</label><select
									class="form-select" id="filtroRol" name="filtroRol"><option
										value="">Todos los perfiles</option>
									<option value="ADMINISTRADOR"
										<%="ADMINISTRADOR".equals(request.getParameter("filtroRol")) ? "selected" : ""%>>Administrador</option>
									<option value="VENDEDOR"
										<%="VENDEDOR".equals(request.getParameter("filtroRol")) ? "selected" : ""%>>Vendedor</option></select>
							</div>
							<div class="col-md-3">
								<label class="visually-hidden" for="filtroEstado">Estado</label><select
									class="form-select" id="filtroEstado" name="filtroEstado"><option
										value="">Todos los estados</option>
									<option value="A"
										<%="A".equals(request.getParameter("filtroEstado")) ? "selected" : ""%>>Activo</option>
									<option value="I"
										<%="I".equals(request.getParameter("filtroEstado")) ? "selected" : ""%>>Inactivo</option></select>
							</div>
							<div class="col-auto">
								<button class="btn btn-marca">Buscar</button>
							</div>
							<div class="col-auto">
								<a class="btn btn-outline-secondary" href="<%=h(url)%>">Todos</a>
							</div>
						</form>
						<div class="table-responsive">
							<table class="table tabla-dashboard align-middle">
								<thead>
									<tr>
										<th>Usuario</th>
										<th>Correo</th>
										<th>Perfil</th>
										<th>Estado</th>
										<th>Último acceso</th>
										<th>Acciones</th>
									</tr>
								</thead>
								<tbody>
									<%
									if (cuentas.isEmpty()) {
									%><tr>
										<td colspan="6" class="text-center py-4">No se
											encontraron usuarios.</td>
									</tr>
									<%
									}
									for (var u : cuentas) {
									boolean activo = "A".equals(u.estado()) && "A".equals(u.estadoEmpleado());
									%><tr>
										<td><strong><%=h(u.nombres() + " " + u.apellidos())%></strong><br>
										<small><%=h(u.dni())%><%=u.id() == actor ? " · Mi cuenta" : ""%></small></td>
										<td class="usuario-correo"><%=h(u.correo())%></td>
										<td><%=h(u.rol())%></td>
										<td><span
											class="badge <%=activo ? "text-bg-success" : "text-bg-secondary"%>"><%=activo ? "Activo" : "Inactivo"%></span>
											<%
											if (!"A".equals(u.estadoEmpleado())) {
											%><br>
										<small>Empleado inactivo</small>
											<%
											}
											%></td>
										<td><%=u.ultimoAcceso() == null ? "Sin acceso" : h(u.ultimoAcceso())%></td>
										<td><div class="d-flex flex-wrap gap-1">
												<a class="btn btn-sm btn-outline-secondary"
													href="<%=h(url)%>?accion=editar&amp;id=<%=u.id()%>">Editar</a>
												<%
												if (u.id() != actor) {
												%><a
													class="btn btn-sm btn-outline-secondary"
													href="<%=h(url)%>?accion=restablecer&amp;id=<%=u.id()%>">Restablecer
													clave</a>
												<%
												} else {
												%><a class="btn btn-sm btn-outline-secondary"
													href="<%=h(request.getContextPath())%>/cambiar-password">Mi
													contraseña</a>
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
						<p class="small text-muted mb-0">Para activar o desactivar una
							cuenta, utilice Editar. No se eliminan usuarios ni se muestran
							sus hashes.</p>
					</section>
				</div>
			</main><jsp:include page="/WEB-INF/vistas/componentes/pie.jsp" /></div>
	</div>
	<script
		src="${pageContext.request.contextPath}/assets/vendor/bootstrap/js/bootstrap.bundle.min.js"></script>
	<script src="${pageContext.request.contextPath}/assets/js/dashboard.js"></script>
	<script>(function(){const e=document.getElementById('empleado'),d=document.getElementById('datosEmpleado');if(e&&d){function cambiar(){const nuevo=e.value==='0';d.hidden=!nuevo;for(const i of d.querySelectorAll('input'))i.disabled=!nuevo;}e.addEventListener('change',cambiar);cambiar();}const p=document.getElementById('password'),c=document.getElementById('confirmacion');if(p&&c){function validar(){c.setCustomValidity(p.value===c.value?'':'Las contraseñas no coinciden.');}p.addEventListener('input',validar);c.addEventListener('input',validar);}})();</script>
</body>
</html>