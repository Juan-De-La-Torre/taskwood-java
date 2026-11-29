<%@ page contentType="text/html;charset=UTF-8" language="java"
         import="java.util.List, com.taskwood.inventario.modelo.Producto, com.taskwood.inventario.util.Html" %>
<%-- Declaracion JSP: metodo auxiliar disponible en toda la pagina --%>
<%! private String claseEstado(Producto p) { return p.isStockBajo() ? "bajo" : "ok"; } %>
<jsp:include page="encabezado.jsp">
    <jsp:param name="titulo" value="Gestion de inventario"/>
</jsp:include>
<%
    List<Producto> productos = (List<Producto>) request.getAttribute("productos");
    String mensaje = (String) request.getAttribute("mensaje");
    String buscar = (String) request.getAttribute("buscar");
    int bajos = 0;
    for (Producto p : productos) { if (p.isStockBajo()) bajos++; }
%>
<% if (mensaje != null) { %>
    <p class="mensaje"><%= Html.esc(mensaje) %></p>
<% } %>

<%-- Formulario HTML con metodo GET: busqueda --%>
<form method="get" action="${pageContext.request.contextPath}/productos" class="fila">
    <input type="text" name="buscar" placeholder="Buscar producto" value="<%= Html.esc(buscar) %>">
    <button type="submit">Buscar</button>
    <a class="boton" href="${pageContext.request.contextPath}/productos?accion=nuevo">+ Nuevo producto</a>
</form>

<p class="alerta <%= bajos > 0 ? "" : "sin" %>">
    <%= bajos > 0 ? "Alerta: " + bajos + " producto(s) por debajo del stock minimo"
                  : "Todos los productos estan sobre el stock minimo" %>
</p>

<div class="tabla-wrap">
<table>
    <thead><tr><th>Producto</th><th>Categoria</th><th>Stock</th><th>Minimo</th><th>Estado</th><th>Acciones</th></tr></thead>
    <tbody>
    <% if (productos.isEmpty()) { %>
        <tr><td colspan="6">No hay productos para mostrar.</td></tr>
    <% } %>
    <% for (Producto p : productos) { %>
        <tr>
            <td><%= Html.esc(p.getNombre()) %></td>
            <td><%= Html.esc(p.getCategoria()) %></td>
            <td><%= p.getStock() %></td>
            <td><%= p.getMinimo() %></td>
            <td class="<%= claseEstado(p) %>"><%= p.isStockBajo() ? "Stock bajo" : "Disponible" %></td>
            <td>
                <a href="${pageContext.request.contextPath}/productos?accion=editar&id=<%= p.getId() %>">Editar</a> |
                <a href="${pageContext.request.contextPath}/productos?accion=confirmar&id=<%= p.getId() %>">Eliminar</a>
            </td>
        </tr>
    <% } %>
    </tbody>
</table>
</div>
<jsp:include page="pie.jsp"/>
