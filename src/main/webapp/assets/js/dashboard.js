
/* FULLDETALLE.PE - Interacciones del dashboard */

document.addEventListener("DOMContentLoaded", function () {

    const body = document.body;

    const btnMenu = document.getElementById("btnMenu");

    const sidebar = document.getElementById("sidebar");

    const overlay = document.getElementById("sidebarOverlay");

    const pantallaMovil = window.matchMedia(
        "(max-width: 991px)"
    );

    /* Verificar componentes */

    if (!btnMenu || !sidebar) {
        return;
    }

    /* Actualizar estado de accesibilidad */

    function actualizarEstado() {

        const abierto = pantallaMovil.matches
            ? body.classList.contains("sidebar-abierto")
            : !body.classList.contains("sidebar-colapsado");

        btnMenu.setAttribute(
            "aria-expanded",
            String(abierto)
        );

        sidebar.setAttribute(
            "aria-hidden",
            String(!abierto)
        );

        sidebar.inert = !abierto;

    }

    /* Cerrar menu en dispositivos moviles */

    function cerrarMenuMovil() {

        if (sidebar.contains(document.activeElement)) {
            btnMenu.focus();
        }

        body.classList.remove("sidebar-abierto");

        actualizarEstado();

    }

    /* Mostrar u ocultar menu */

    btnMenu.addEventListener("click", function () {

        if (pantallaMovil.matches) {

            body.classList.toggle("sidebar-abierto");

        } else {

            body.classList.toggle("sidebar-colapsado");

        }

        actualizarEstado();

    });

    /* Cerrar menu al pulsar fuera */

    if (overlay) {

        overlay.addEventListener(
            "click",
            cerrarMenuMovil
        );

    }

    /* Cerrar menu con la tecla Escape */

    document.addEventListener("keydown", function (evento) {

        if (evento.key === "Escape") {

            if (body.classList.contains("sidebar-abierto")) {

                cerrarMenuMovil();

                btnMenu.focus();

            }

        }

    });

    /* Ajustar menu al cambiar de pantalla */

    pantallaMovil.addEventListener("change", function () {

        if (sidebar.contains(document.activeElement)) {
            btnMenu.focus();
        }

        body.classList.remove("sidebar-abierto");

        body.classList.remove("sidebar-colapsado");

        actualizarEstado();

    });

    /* Modulos pendientes de implementacion */

    const modulosPendientes =
        document.querySelectorAll(".modulo-pendiente");

    modulosPendientes.forEach(function (enlace) {

        enlace.addEventListener("click", function (evento) {

            evento.preventDefault();

            const modulo = enlace.textContent.trim();

            alert(
                "FULLDETALLE.PE\n\n" +
                "El módulo " + modulo +
                " se encuentra en desarrollo."
            );

            if (pantallaMovil.matches) {

                cerrarMenuMovil();

            }

        });

    });

    /* Inicializar estado del menu */

    actualizarEstado();

});
