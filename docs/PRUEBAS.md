# Informe de pruebas - Modulo web de inventario (GA7-220501096-AA2-EV02)

**Entorno de prueba:** Linux, JDK 21, Apache Tomcat 10.1.61, MariaDB 10.11 (compatible con MySQL). El codigo se compilo con `javac`,
se desplego como aplicacion web en Tomcat y se probo con peticiones HTTP reales (GET y POST) al servlet, verificando cada resultado
directamente en la base de datos. El script esta en `docs/pruebas_curl.sh` y su salida sin editar en `docs/resultado_pruebas.txt`.

**Resultado: 28 de 28 pruebas aprobadas.**

| # | Grupo | Prueba | Esperado | Obtenido | Resultado |
|---|-------|--------|----------|----------|-----------|
| 1 | P01 Listar | codigo HTTP | 200 | 200 | Aprobada |
| 2 | P01 Listar | filas en BD | 4 | 4 | Aprobada |
| 3 | P02 Registrar Valido | redireccion PRG | 302 | 302 | Aprobada |
| 4 | P02 Registrar Valido | mensaje flash | 1 | 1 | Aprobada |
| 5 | P02 Registrar Valido | fila guardada en BD | 1 | 1 | Aprobada |
| 6 | P03 Validacion | vuelve al formulario | 200 | 200 | Aprobada |
| 7 | P03 Validacion | errores mostrados (4 validaciones) | 4 | 4 | Aprobada |
| 8 | P03 Validacion | BD sin cambios | 5 | 5 | Aprobada |
| 9 | P04 Buscar | coincidencias 'tablero' | 1 | 1 | Aprobada |
| 10 | P04 Buscar | no coincide con otros | 0 | 0 | Aprobada |
| 11 | P05 Editar | formulario precargado | 1 | 1 | Aprobada |
| 12 | P06 Actualizar | redireccion | 302 | 302 | Aprobada |
| 13 | P06 Actualizar | mensaje flash | 1 | 1 | Aprobada |
| 14 | P06 Actualizar | BD actualizada | Lija grano 220|7 | Lija grano 220|7 | Aprobada |
| 15 | P06 Actualizar | alerta de stock bajo (Tablero 4<5, Colchon 3<=3, Lija 7<10) | 3 | 3 | Aprobada |
| 16 | P07 Eliminar Seguro | pantalla de confirmacion (GET) | 200 | 200 | Aprobada |
| 17 | P07 Eliminar Seguro | GET accion=eliminar NO borra | 1 | 1 | Aprobada |
| 18 | P07 Eliminar Seguro | POST eliminar redirige | 302 | 302 | Aprobada |
| 19 | P07 Eliminar Seguro | mensaje flash | 1 | 1 | Aprobada |
| 20 | P07 Eliminar Seguro | fila eliminada en BD | 0 | 0 | Aprobada |
| 21 | P08 Errores Y Seguridad | id inexistente -> redirige | 302 | 302 | Aprobada |
| 22 | P08 Errores Y Seguridad | id no numerico -> redirige | 302 | 302 | Aprobada |
| 23 | P08 Errores Y Seguridad | accion POST invalida -> 400 | 400 | 400 | Aprobada |
| 24 | P08 Errores Y Seguridad | SQL injection en buscar no rompe (200) | 200 | 200 | Aprobada |
| 25 | P08 Errores Y Seguridad | SQL injection no devuelve todo | 0 | 0 | Aprobada |
| 26 | P08 Errores Y Seguridad | XSS escapado en el listado | 0 | 0 | Aprobada |
| 27 | P08 Errores Y Seguridad | XSS guardado como texto escapado | 1 | 1 | Aprobada |
| 28 | P08 Errores Y Seguridad | JSP no accesibles directo (WEB-INF) | 404 | 404 | Aprobada |

## Evidencia visual (carpeta `capturas/`)
| Captura | Muestra |
|---|---|
| 01_listado.png | Listado con alerta de stock bajo |
| 02_registrar.png / 03_registro_exitoso.png | Formulario de registro y mensaje de exito |
| 04_validacion.png | Errores de validacion (nombre vacio, stock no numerico, minimo negativo) |
| 05_editar.png / 06_actualizado.png | Edicion y mensaje de actualizacion |
| 07_confirmar_eliminar.png / 08_eliminado.png | Confirmacion y eliminacion por POST |
| 09_busqueda.png | Busqueda por nombre (GET) |
| 10_tomcat.png | Registro de Tomcat con la aplicacion desplegada |

## Errores encontrados durante las pruebas (y como se resolvieron)
| Problema | Causa | Solucion |
|---|---|---|
| HTTP 500 en `/productos` al primer arranque | MariaDB no escuchaba por TCP (puerto 3306), solo por socket local | Iniciar el servidor con red habilitada. La app mostro `error.jsp` en vez de caerse, y el detalle quedo en el log de Tomcat. |
| Una prueba fallo al inicio por un valor esperado mal calculado | El script esperaba 2 productos con stock bajo, pero tras editar la Lija (7 < 10) correctamente eran 3 | Se corrigio la expectativa; el comportamiento de la app era el correcto. |

## Notas
- Las pruebas se ejecutaron con MariaDB: el driver cambia (`org.mariadb.jdbc.Driver`, URL `jdbc:mariadb://`) pero el SQL y el codigo son los mismos. Con MySQL se usa `mysql-connector-j`, ya declarado en el `pom.xml`.
- Maven no se pudo usar en el entorno de prueba (sin acceso a Maven Central): el WAR se armo con `javac` y las mismas dependencias.
- El usuario de la base de datos de las pruebas fue uno dedicado con permisos solo de SELECT, INSERT, UPDATE y DELETE (no `root`).
