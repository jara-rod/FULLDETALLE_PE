
<%@ page language="java"
    contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>

<header class="cabecera">

    <!-- Lado izquierdo -->

    <div class="cabecera-izquierda">

        <button type="button"
                class="btn-menu"
                id="btnMenu"
                aria-label="Mostrar u ocultar menú"
                aria-controls="sidebar"
                aria-expanded="true">

            &#9776;

        </button>

        <div class="cabecera-titulo">

            <h1>

                ${empty requestScope.tituloPagina
                    ? 'Panel principal'
                    : requestScope.tituloPagina}

            </h1>

            <span>
                Sistema de gestión comercial
            </span>

        </div>

    </div>

    <!-- Lado derecho -->

    <div class="cabecera-derecha">

        <div class="usuario-avatar">

            ${sessionScope.rol eq 'ADMINISTRADOR'
                ? 'AD' : 'VE'}

        </div>

        <div class="usuario-informacion">

            <span class="usuario-nombre">

                ${sessionScope.rol eq 'ADMINISTRADOR'
                    ? 'Administrador' : 'Vendedor'}

            </span>

            <span class="usuario-rol">

                ${sessionScope.rol eq 'ADMINISTRADOR'
                    ? 'ADMINISTRADOR' : 'VENDEDOR'}

            </span>

        </div>

    </div>

</header>
