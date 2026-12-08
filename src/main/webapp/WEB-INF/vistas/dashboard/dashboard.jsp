
<%@ page language="java"
    contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>

<!DOCTYPE html>
<html lang="es">

<head>

    <meta charset="UTF-8">

    <meta name="viewport"
          content="width=device-width, initial-scale=1.0">

    <title>FULLDETALLE.PE | Dashboard</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/vendor/bootstrap/css/bootstrap.min.css">

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/estilos.css">

</head>

<body>

    <main class="container py-5">

        <div class="card border-0 shadow-sm">

            <div class="card-body p-5 text-center">

                <img
                    src="${pageContext.request.contextPath}/assets/img/logo-fulldetalle.png"
                    alt="FULLDETALLE.PE"
                    style="width: 100%; max-width: 220px;">

                <h1 class="login-title mt-4">
                    ¡Bienvenido a FULLDETALLE.PE!
                </h1>

                <div class="alert alert-success mt-4">

                    Inicio de sesión exitoso.

                </div>

                <p>Usuario autenticado correctamente.</p>

                <p>
                    Rol asignado:
                    <strong>${sessionScope.rol}</strong>
                </p>

                <p class="text-muted">

                    Sistema de gestión comercial,
                    pedidos e inventario.

                </p>
				
				<form method="post"
				      action="${pageContext.request.contextPath}/logout">
				
				    <button type="submit"
				            class="btn btn-principal mt-3">
				
				        Cerrar sesión
				
				    </button>
				
				</form>
								

            </div>

        </div>

    </main>

</body>

</html>
