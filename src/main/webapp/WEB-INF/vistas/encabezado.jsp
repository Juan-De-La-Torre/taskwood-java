<%@ page contentType="text/html;charset=UTF-8" language="java" import="com.taskwood.inventario.util.Html" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><%= Html.esc(request.getParameter("titulo")) %> - Taskwood</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
</head>
<body>
<header class="barra">
    <span class="logo">TaskWood</span>
    <a href="${pageContext.request.contextPath}/productos">Inventario</a>
</header>
<main class="contenedor">
    <h1><%= Html.esc(request.getParameter("titulo")) %></h1>
