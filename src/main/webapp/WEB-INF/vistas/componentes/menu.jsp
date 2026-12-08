
<%@ page language="java"
    contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>

<%
    boolean administrador =
        "ADMINISTRADOR".equals(
            session.getAttribute("rol"));
%>

<aside class="sidebar" id="sidebar">

    <!-- Identidad corporativa -->

    <div class="sidebar-brand">

        <img
            src="${pageContext.request.contextPath}/assets/img/logo-fulldetalle.png"
            alt="Full Detalle.pe"
            class="sidebar-logo">

        <span class="sidebar-subtitle">
            SISTEMA DE GESTIÓN
        </span>

    </div>

    <!-- Menu de navegacion -->

    <nav class="sidebar-nav">

        <div class="menu-seccion">
            GENERAL
        </div>

        <a href="${pageContext.request.contextPath}/dashboard"
           class="menu-link ${requestScope.moduloActivo eq 'dashboard' ? 'activo' : ''}">

            <span class="menu-icono">&#9638;</span>
            <span>Panel principal</span>

        </a>

        <div class="menu-seccion">
            MANTENIMIENTOS
        </div>

        <% if (administrador) { %>

            <a href="#"
               class="menu-link modulo-pendiente">

                <span class="menu-icono">&#9635;</span>
                <span>Productos</span>

            </a>

        <% } %>

        <a href="#"
           class="menu-link modulo-pendiente">

            <span class="menu-icono">&#9823;</span>
            <span>Clientes</span>

        </a>

        <% if (administrador) { %>

            <a href="#"
               class="menu-link modulo-pendiente">

                <span class="menu-icono">&#9636;</span>
                <span>Insumos</span>

            </a>

        <% } %>

        <div class="menu-seccion">
            OPERACIONES
        </div>

        <a href="#"
           class="menu-link modulo-pendiente">

            <span class="menu-icono">&#10010;</span>
            <span>Registrar pedido</span>

        </a>

        <a href="#"
           class="menu-link modulo-pendiente">

            <span class="menu-icono">&#9776;</span>
            <span>Consultar pedidos</span>

        </a>

        <a href="#"
           class="menu-link modulo-pendiente">

            <span class="menu-icono">&#9638;</span>
            <span>Stock de insumos</span>

        </a>

        <% if (administrador) { %>

            <div class="menu-seccion">
                REPORTES
            </div>

            <a href="#"
               class="menu-link modulo-pendiente">

                <span class="menu-icono">&#9652;</span>
                <span>Ventas por periodo</span>

            </a>

            <a href="#"
               class="menu-link modulo-pendiente">

                <span class="menu-icono">&#9636;</span>
                <span>Productos vendidos</span>

            </a>

        <% } %>

    </nav>

    <!-- Cierre de sesion -->

    <div class="sidebar-footer">

        <form method="post"
              action="${pageContext.request.contextPath}/logout">

            <button type="submit"
                    class="menu-link menu-logout">

                <span class="menu-icono">&#8618;</span>
                <span>Cerrar sesión</span>

            </button>

        </form>

    </div>

</aside>
