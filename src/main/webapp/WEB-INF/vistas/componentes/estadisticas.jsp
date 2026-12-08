
<%@ page language="java"
    contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>

<%@ page import="entidades.Dashboard"%>
<%@ page import="entidades.ResumenPedido"%>
<%@ page import="java.math.BigDecimal"%>
<%@ page import="java.math.RoundingMode"%>
<%@ page import="java.util.Map"%>
<%@ page import="java.time.format.DateTimeFormatter"%>

<%!
    private String escapar(String valor) {

        if (valor == null) {
            return "";
        }

        return valor.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#39;");
    }

    private String moneda(BigDecimal importe) {

        if (importe == null) {
            importe = BigDecimal.ZERO;
        }

        return "S/ " + importe.setScale(
            2, RoundingMode.HALF_UP).toPlainString();
    }
%>

<%
    Dashboard datos =
        (Dashboard) request.getAttribute("dashboard");

    boolean administrador = "ADMINISTRADOR".equals(
        session.getAttribute("rol"));

    DateTimeFormatter formatoFecha =
        DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
%>

<% if (datos == null) { %>

    <div class="alert alert-warning">
        No se encuentra disponible la información estadística.
    </div>

<% } else { %>

    <section class="dashboard-grid">

        <% if (administrador) { %>

            <!-- Evolucion de ventas -->

            <article class="panel-card">

                <h3 class="panel-titulo">
                    Evolución de ventas
                </h3>

                <p class="grafico-descripcion">
                    Ventas confirmadas de los últimos 6 meses
                </p>

                <%
                    BigDecimal maximo = BigDecimal.ZERO;

                    for (BigDecimal valor :
                            datos.getEvolucionVentas().values()) {

                        maximo = maximo.max(valor);

                    }
                %>

                <div class="grafico-ventas">

                    <%
                        for (Map.Entry<String, BigDecimal> venta :
                                datos.getEvolucionVentas().entrySet()) {

                            int porcentaje = maximo.signum() > 0
                                ? venta.getValue()
                                    .multiply(BigDecimal.valueOf(100))
                                    .divide(maximo, 0,
                                        RoundingMode.HALF_UP)
                                    .intValue()
                                : 0;

                            porcentaje = Math.max(
                                0, Math.min(100, porcentaje));
                    %>

                        <div class="grafico-fila">

                            <span class="grafico-periodo">
                                <%= escapar(venta.getKey()) %>
                            </span>

                            <div class="grafico-pista">

                                <div class="grafico-barra"
                                     style="width: <%= porcentaje %>%">
                                </div>

                            </div>

                            <strong class="grafico-monto">
                                <%= moneda(venta.getValue()) %>
                            </strong>

                        </div>

                    <% } %>

                </div>

                <% if (maximo.signum() == 0) { %>

                    <p class="grafico-nota">
                        No se registran ventas confirmadas
                        durante este periodo.
                    </p>

                <% } %>

            </article>

        <% } else { %>

            <!-- Resumen operativo del vendedor -->

            <article class="panel-card">

                <h3 class="panel-titulo">
                    Resumen de operaciones
                </h3>

                <p class="grafico-descripcion">
                    Seguimiento de pedidos del negocio
                </p>

                <div class="resumen-operativo">

                    <div class="resumen-operativo-item">

                        <span>Pedidos registrados</span>

                        <strong>
                            <%= datos.getTotalPedidos() %>
                        </strong>

                    </div>

                    <div class="resumen-operativo-item">

                        <span>Pendientes de pago</span>

                        <strong>
                            <%= datos.getEstadoPedidos()
                                .getOrDefault("PENDIENTE_PAGO", 0) %>
                        </strong>

                    </div>

                </div>

                <% if (datos.getTotalPedidos() == 0) { %>

                    <p class="grafico-nota">
                        Todavía no existen pedidos registrados.
                    </p>

                <% } %>

            </article>

        <% } %>

        <!-- Estado de pedidos -->

        <article class="panel-card">

            <h3 class="panel-titulo">
                Estado de pedidos
            </h3>

            <% if (datos.getEstadoPedidos().isEmpty()) { %>

                <div class="panel-vacio">

                    No existen pedidos registrados.

                </div>

            <% } else { %>

                <%
                    long totalEstados = datos.getEstadoPedidos()
                        .values().stream()
                        .mapToLong(Integer::longValue)
                        .sum();
                %>

                <div class="grafico-estados">

                    <%
                        for (Map.Entry<String, Integer> estado :
                                datos.getEstadoPedidos().entrySet()) {

                            long porcentaje = totalEstados > 0
                                ? Math.round(
                                    estado.getValue() * 100.0
                                    / totalEstados)
                                : 0;
                    %>

                        <div class="estado-fila">

                            <div class="estado-encabezado">

                                <span>
                                    <%= escapar(estado.getKey()
                                        .replace('_', ' ')) %>
                                </span>

                                <strong>
                                    <%= estado.getValue() %>
                                </strong>

                            </div>

                            <div class="grafico-pista">

                                <div class="grafico-barra"
                                     style="width: <%= porcentaje %>%">
                                </div>

                            </div>

                        </div>

                    <% } %>

                </div>

            <% } %>

        </article>

    </section>

    <!-- Ultimos pedidos registrados -->

    <section class="panel-card">

        <h3 class="panel-titulo">
            Últimos pedidos registrados
        </h3>

        <div class="table-responsive">

            <table class="table tabla-dashboard">

                <thead>

                    <tr>
                        <th>Código</th>
                        <th>Cliente</th>
                        <th>Fecha</th>
                        <th>Total</th>
                        <th>Estado</th>
                    </tr>

                </thead>

                <tbody>

                    <% if (datos.getUltimosPedidos().isEmpty()) { %>

                        <tr>

                            <td colspan="5"
                                class="text-center py-4">

                                No existen pedidos registrados.

                            </td>

                        </tr>

                    <% } else {

                        for (ResumenPedido pedido :
                                datos.getUltimosPedidos()) {
                    %>

                        <tr>

                            <td>
                                <%= escapar(pedido.getNroPedido()) %>
                            </td>

                            <td>
                                <%= escapar(pedido.getCliente()) %>
                            </td>

                            <td>
                                <%= pedido.getFechaHoraRegistro()
                                    .format(formatoFecha) %>
                            </td>

                            <td>
                                <%= moneda(pedido.getTotal()) %>
                            </td>

                            <td>

                                <span class="estado-pedido">

                                    <%= escapar(pedido.getEstadoPedido()
                                        .replace('_', ' ')) %>

                                </span>

                            </td>

                        </tr>

                    <% }
                    } %>

                </tbody>

            </table>

        </div>

    </section>

<% } %>
