
<%@ page language="java"
    contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>

<!DOCTYPE html>
<html lang="es">

<head>

    <meta charset="UTF-8">

    <meta name="viewport"
          content="width=device-width, initial-scale=1.0">

    <title>FULLDETALLE.PE | Inicio de sesión</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/vendor/bootstrap/css/bootstrap.min.css">

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/estilos.css">

</head>

<body>

    <main class="container-fluid">

        <div class="row login-container">

            <!-- Identidad visual -->

            <section class="col-md-6 login-brand">

                <img
                    src="${pageContext.request.contextPath}/assets/img/logo-fulldetalle.png"
                    alt="Full Detalle.pe - Tienda de regalos"
                    class="img-fluid logo-corporativo">

                <p class="brand-subtitle">

                    DETALLES QUE ENAMORAN

                </p>

                <p class="mt-4">

                    Sistema de gestión comercial,
                    pedidos e inventario.

                </p>

            </section>

            <!-- Formulario de acceso -->

            <section class="col-md-6 login-panel">

                <div class="login-form">

                    <h2 class="login-title">

                        ¡Bienvenido!

                    </h2>

                    <p class="text-muted mb-4">

                        Ingresa a tu cuenta para continuar.

                    </p>

                    <form method="post"
                          action="${pageContext.request.contextPath}/login">

                        <!-- Mensaje de error -->

                        <% if (request.getAttribute("error") != null) { %>

                            <div class="alert alert-danger"
                                 role="alert">

                                ${requestScope.error}

                            </div>

                        <% } %>

                        <!-- Correo electronico -->

                        <div class="mb-3">

                            <label for="usuario"
                                   class="form-label">

                                Correo electrónico

                            </label>

                            <input type="email"
                                   class="form-control"
                                   id="usuario"
                                   name="usuario"
                                   placeholder="Ingrese su correo electrónico"
                                   autocomplete="username"
                                   maxlength="120"
                                   required>

                        </div>

                        <!-- Contraseña -->

                        <div class="mb-4">

                            <label for="clave"
                                   class="form-label">

                                Contraseña

                            </label>

                            <div class="input-group">

                                <input type="password"
                                       class="form-control"
                                       id="clave"
                                       name="clave"
                                       placeholder="Ingrese su contraseña"
                                       autocomplete="current-password"
                                       maxlength="256"
                                       required>

                                <button type="button"
                                        class="btn btn-outline-secondary"
                                        id="mostrarClave"
                                        aria-pressed="false">

                                    Mostrar

                                </button>

                            </div>

                        </div>

                        <!-- Boton de acceso -->

                        <button type="submit"
                                class="btn btn-principal w-100">

                            Iniciar sesión

                        </button>

                    </form>

                    <div class="login-footer">

                        <p>Sistema de gestión FULLDETALLE.PE</p>

                        <p>© 2026 - Todos los derechos reservados.</p>

                    </div>

                </div>

            </section>

        </div>

    </main>

    <script src="${pageContext.request.contextPath}/assets/vendor/bootstrap/js/bootstrap.bundle.min.js"></script>

    <script src="${pageContext.request.contextPath}/assets/js/principal.js"></script>

</body>

</html>
