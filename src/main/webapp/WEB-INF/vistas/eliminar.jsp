<%@ page contentType="text/html;charset=UTF-8" language="java"
         import="com.taskwood.inventario.modelo.Producto, com.taskwood.inventario.util.Html" %>
<jsp:include page="encabezado.jsp"><jsp:param name="titulo" value="Eliminar producto"/></jsp:include>
<% Producto p = (Producto) request.getAttribute("producto"); %>
<p>Va a eliminar el producto <strong><%= Html.esc(p.getNombre()) %></strong>
   (<%= Html.esc(p.getCategoria()) %>, stock <%= p.getStock() %>). Esta accion no se puede deshacer.</p>
<%-- La eliminacion se hace por POST, nunca por un enlace GET --%>
<form method="post" action="${pageContext.request.contextPath}/productos" class="fila">
    <input type="hidden" name="accion" value="eliminar">
    <input type="hidden" name="id" value="<%= p.getId() %>">
    <button type="submit" class="peligro">Si, eliminar</button>
    <a class="boton secundario" href="${pageContext.request.contextPath}/productos">Cancelar</a>
</form>
<jsp:include page="pie.jsp"/>
