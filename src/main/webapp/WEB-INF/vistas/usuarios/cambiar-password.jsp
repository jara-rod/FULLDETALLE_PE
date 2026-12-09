<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%!private String h(Object v) {
		return v == null
				? ""
				: v.toString().replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")
						.replace("'", "&#39;");
	}%>
<!DOCTYPE html>
<html lang="es">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width,initial-scale=1">
<title>FULLDETALLE.PE | Mi contraseña</title>
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/assets/vendor/bootstrap/css/bootstrap.min.css">
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/assets/css/dashboard.css?v=3">
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/assets/css/mantenimientos.css?v=1">
</head>
<body class="dashboard-body">
	<div class="dashboard-layout"><jsp:include
			page="/WEB-INF/vistas/componentes/menu.jsp" /><div
			class="sidebar-overlay" id="sidebarOverlay" aria-hidden="true"></div>
		<div class="dashboard-main"><jsp:include
				page="/WEB-INF/vistas/componentes/cabecera.jsp" />
			<main class="dashboard-contenido">
				<div class="dashboard-encabezado">
					<h2>Mi contraseña</h2>
					<p>Protege tu cuenta actualizando tu clave de acceso.</p>
				</div>
				<%
				if (request.getAttribute("error") != null) {
				%><div
					class="alert alert-danger"><%=h(request.getAttribute("error"))%></div>
				<%
				}
				%>
				<section class="panel-card mantenimiento-panel"
					style="max-width: 650px">
					<h3 class="panel-titulo">Cambiar contraseña</h3>
					<form method="post"
						action="${pageContext.request.contextPath}/cambiar-password"
						autocomplete="off">
						<input type="hidden" name="csrf"
							value="<%=h(session.getAttribute("csrfClave"))%>">
						<div class="mb-3">
							<label class="form-label" for="actual">Contraseña actual</label><input
								class="form-control" id="actual" name="actual" type="password"
								autocomplete="current-password" maxlength="128" required>
						</div>
						<div class="mb-3">
							<label class="form-label" for="nueva">Nueva contraseña</label><input
								class="form-control" id="nueva" name="nueva" type="password"
								autocomplete="new-password" minlength="12" maxlength="128"
								required><small class="text-muted">Utiliza al
								menos 12 caracteres y una clave exclusiva para el sistema.</small>
						</div>
						<div class="mb-3">
							<label class="form-label" for="confirmacion">Confirmar
								contraseña nueva</label><input class="form-control" id="confirmacion"
								name="confirmacion" type="password" autocomplete="new-password"
								minlength="12" maxlength="128" required>
						</div>
						<p class="text-muted small">Al guardar, se cerrará tu sesión.
							Ingresa nuevamente con tu nueva contraseña.</p>
						<div class="d-flex gap-2">
							<button class="btn btn-marca" type="submit">Cambiar
								contraseña</button>
							<a class="btn btn-outline-secondary"
								href="${pageContext.request.contextPath}/dashboard">Cancelar</a>
						</div>
					</form>
				</section>
			</main><jsp:include page="/WEB-INF/vistas/componentes/pie.jsp" /></div>
	</div>
	<script
		src="${pageContext.request.contextPath}/assets/vendor/bootstrap/js/bootstrap.bundle.min.js"></script>
	<script src="${pageContext.request.contextPath}/assets/js/dashboard.js"></script>
	<script>
		(function() {
			const n = document.getElementById('nueva'), c = document
					.getElementById('confirmacion');
			function v() {
				c.setCustomValidity(n.value === c.value ? ''
						: 'Las contraseñas no coinciden.');
			}
			n.addEventListener('input', v);
			c.addEventListener('input', v);
		})();
	</script>
</body>
</html>