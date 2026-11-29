<%@ page contentType="text/html;charset=UTF-8" language="java"
         import="java.util.List, com.taskwood.inventario.modelo.Producto, com.taskwood.inventario.util.Html, com.taskwood.inventario.util.ValidadorProducto" %>
<jsp:include page="encabezado.jsp"><jsp:param name="titulo" value="Editar producto"/></jsp:include>
<%
    Producto p = (Producto) request.getAttribute("producto");
    List<String> errores = (List<String>) request.getAttribute("errores");
    String stock = request.getAttribute("stockTexto") != null ? (String) request.getAttribute("stockTexto") : String.valueOf(p.getStock());
    String minimo = request.getAttribute("minimoTexto") != null ? (String) request.getAttribute("minimoTexto") : String.valueOf(p.getMinimo());
%>
<% if (errores != null) { %>
    <ul class="errores"><% for (String e : errores) { %><li><%= Html.esc(e) %></li><% } %></ul>
<% } %>
<form method="post" action="${pageContext.request.contextPath}/productos" class="formulario">
    <input type="hidden" name="accion" value="actualizar">
    <input type="hidden" name="id" value="<%= p.getId() %>">
    <label>Nombre <input type="text" name="nombre" maxlength="120" required value="<%= Html.esc(p.getNombre()) %>"></label>
    <label>Categoria
        <select name="categoria" required>
            <% for (String c : ValidadorProducto.CATEGORIAS) { %>
                <option <%= c.equals(p.getCategoria()) ? "selected" : "" %>><%= c %></option>
            <% } %>
        </select>
    </label>
    <label>Stock <input type="number" name="stock" min="0" required value="<%= Html.esc(stock) %>"></label>
    <label>Stock minimo <input type="number" name="minimo" min="0" required value="<%= Html.esc(minimo) %>"></label>
    <div class="fila">
        <button type="submit">Actualizar</button>
        <a class="boton secundario" href="${pageContext.request.contextPath}/productos">Cancelar</a>
    </div>
</form>
<jsp:include page="pie.jsp"/>
