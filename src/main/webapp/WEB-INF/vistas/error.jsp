<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true"
         import="com.taskwood.inventario.util.Html" %>
<jsp:include page="encabezado.jsp"><jsp:param name="titulo" value="Ocurrio un problema"/></jsp:include>
<p class="errores"><%= request.getAttribute("mensajeError") != null
        ? Html.esc(request.getAttribute("mensajeError")) : "La pagina solicitada no existe o no esta disponible." %></p>
<a class="boton" href="${pageContext.request.contextPath}/productos">Volver al inventario</a>
<jsp:include page="pie.jsp"/>
