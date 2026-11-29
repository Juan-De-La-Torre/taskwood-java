<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%-- Punto de entrada: redirige al servlet que lista el inventario --%>
<% response.sendRedirect(request.getContextPath() + "/productos"); %>
