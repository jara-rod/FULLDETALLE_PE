
/* FULLDETALLE.PE - Funciones generales */

document.addEventListener("DOMContentLoaded", function () {

    const boton = document.getElementById("mostrarClave");
    const clave = document.getElementById("clave");

    if (boton && clave) {

        boton.addEventListener("click", function () {

            const mostrar = clave.type === "password";

            clave.type = mostrar ? "text" : "password";

            boton.textContent = mostrar ? "Ocultar" : "Mostrar";

            boton.setAttribute("aria-pressed", mostrar);

        });

    }

});
