# Informe de pruebas - Modulo web de inventario (GA7-220501096-AA2-EV02)

**Entorno de prueba:** Linux, JDK 21, Apache Tomcat 10.1, MariaDB 10.11 (motor compatible con MySQL),
despliegue del WAR con el mismo codigo del proyecto. Las pruebas se hicieron con `curl` enviando formularios
GET y POST reales al servlet y verificando el resultado en la base de datos.

**Resultado: 25 de 25 pruebas aprobadas.**

| # | Prueba | Esperado | Obtenido | Resultado |
|---|--------|----------|----------|-----------|
| 1 | GET /productos lista | 200 | 200 (5 filas HTML) | Aprobada |
| 2 | GET buscar=MDF filtra | 200 | 200 (2 coincidencia) | Aprobada |
| 3 | GET formulario de registro | 200 | 200 (1 form POST) | Aprobada |
| 4 | POST registrar valido (redirige) | 302 | 302 | Aprobada |
| 5 | Mensaje de registro mostrado una vez | 200 | 200 (1) | Aprobada |
| 6 | Fila guardada en la BD | Silla comedor | Silla comedor | Aprobada |
| 7 | POST registrar invalido vuelve al formulario | 200 | 200 (1 errores mostrados) | Aprobada |
| 8 | Dato invalido NO se guardo | 0 | 0 | Aprobada |
| 9 | GET formulario de edicion | 200 | 200 (1 precargado) | Aprobada |
| 10 | POST actualizar valido | 302 | 302 | Aprobada |
| 11 | Cambio guardado (stock 2) | 2 | 2 | Aprobada |
| 12 | Stock bajo se marca en la lista | 200 | 200 (3 filas con stock bajo) | Aprobada |
| 13 | Editar id inexistente redirige | 302 | 302 | Aprobada |
| 14 | Editar id no numerico redirige | 302 | 302 | Aprobada |
| 15 | GET pantalla de confirmacion | 200 | 200 | Aprobada |
| 16 | GET con accion=eliminar NO borra | 200 | 200 (filas: 1) | Aprobada |
| 17 | POST eliminar | 302 | 302 | Aprobada |
| 18 | Fila eliminada de la BD | 0 | 0 | Aprobada |
| 19 | POST accion no valida | 400 | 400 | Aprobada |
| 20 | XSS: el script se escapa al mostrarse | 0 | 0 (escapado: 1) | Aprobada |
| 21 | Inyeccion SQL en buscar no devuelve todo | 200 | 200 (0 celdas; consulta preparada) | Aprobada |
| 22 | Tildes y ñ se guardan bien (UTF-8) | Caracteres ñandú | bytes UTF-8 correctos (C3B1, C3BA) y la pagina muestra "ñandú" | Aprobada |
| 23 | Raiz / redirige a /productos | 302 | 302 | Aprobada |
| 24 | Ruta inexistente muestra pagina de error | 404 | 404 | Aprobada |
| 25 | JSP en WEB-INF no accesibles directamente | 404 | 404 | Aprobada |

## Notas
- Las pruebas se ejecutaron con MariaDB, no con MySQL: el driver cambia (`org.mariadb.jdbc.Driver`) pero el SQL y el codigo del proyecto son los mismos.
  Con MySQL se usa `mysql-connector-j` (ya declarado en el `pom.xml`).
- La compilacion con Maven no se pudo ejecutar en el entorno de prueba (sin acceso a Maven Central): las clases se compilaron con `javac` y el WAR se armo a mano con las mismas piezas.
- Falta registrar las **capturas de pantalla** del navegador (ver `capturas/LEEME.txt`).
