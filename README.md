# Taskwood - Modulo web de inventario (Servlets + JSP)

Evidencia **GA7-220501096-AA2-EV02 - Modulos de software codificados y probados**.
Implementa el caso de uso **CU03 - Gestion de inventario** (historias HU016 y HU013): registrar, consultar,
actualizar y eliminar productos, con alerta de stock bajo.

## Tecnologias
| Capa | Tecnologia |
|---|---|
| Vista | JSP (directivas, scriptlets, expresiones, declaraciones, `jsp:include`, `jsp:param`, EL), HTML5 y CSS |
| Controlador | Servlet (`jakarta.servlet`), metodos **GET** y **POST** |
| Acceso a datos | JDBC con `PreparedStatement` (patron DAO) |
| Base de datos | MySQL 8 |
| Servidor | Apache Tomcat 10.1 |
| Construccion | Maven (WAR), Java 17+ |
| Versionamiento | Git |

## Arquitectura (MVC)
```
Navegador --GET/POST--> ProductoServlet --> ValidadorProducto
                              |-------> ProductoDAO --> ConexionBD --> MySQL
                              '--forward--> JSP (WEB-INF/vistas)
```
Diagrama de clases: `docs/diagrama_clases.png`.

```
src/main/java/com/taskwood/inventario/
    modelo/Producto.java            modelo
    dao/ProductoDAO.java            todo el SQL (consultas preparadas)
    controlador/ProductoServlet.java GET y POST
    util/ConexionBD.java            conexion (credenciales fuera del codigo)
    util/ValidadorProducto.java     validacion antes de convertir a numeros
    util/Html.java                  escape de texto (anti XSS)
src/main/webapp/WEB-INF/vistas/     productos, registrar, editar, eliminar, error (JSP) + encabezado/pie
src/main/webapp/css/estilos.css
database/taskwood.sql               script de la base de datos y datos de ejemplo
docs/                               diagrama de clases e informe de pruebas
```

## Metodos GET y POST
| Metodo | URL / parametros | Accion |
|---|---|---|
| GET | `/productos` (`?buscar=texto`) | Lista y busca (formulario GET) |
| GET | `/productos?accion=nuevo` | Formulario de registro |
| GET | `/productos?accion=editar&id=N` | Formulario de edicion con datos cargados |
| GET | `/productos?accion=confirmar&id=N` | Pantalla de confirmacion de borrado |
| POST | `accion=registrar` | Inserta el producto |
| POST | `accion=actualizar` | Modifica el producto |
| POST | `accion=eliminar` | Elimina el producto (nunca por GET) |

Despues de cada POST exitoso se redirige al listado (patron Post-Redirect-Get).

## Instalacion
**Requisitos:** JDK 17+, Maven 3.9+ (o un IDE con Maven: NetBeans, IntelliJ, Eclipse), MySQL 8 y Apache Tomcat 10.1.

1. **Base de datos**
   ```
   mysql -u root -p < database/taskwood.sql
   ```
   Opcional pero recomendado: cree un usuario dedicado (ver el final del script SQL).
2. **Credenciales** (no se suben a Git): copie `src/main/resources/db.properties.example` como
   `src/main/resources/db.properties` y escriba su usuario y clave de MySQL.
   Tambien se pueden usar las variables de entorno `DB_URL`, `DB_USER`, `DB_PASSWORD`.
3. **Compilar**
   ```
   mvn clean package
   ```
   Genera `target/taskwood-web.war`.
4. **Desplegar:** copie el WAR a `TOMCAT/webapps/` e inicie Tomcat (o ejecute el proyecto desde el IDE con Tomcat 10.1).
5. **Abrir:** `http://localhost:8080/taskwood-web/`

> **Tomcat 9 (javax):** si su Tomcat es la version 9, cambie los `import jakarta.servlet...` por `import javax.servlet...`,
> use `javax.servlet:javax.servlet-api:4.0.1` en el `pom.xml` y el `web.xml` de Servlet 4.0.

## Seguridad y buenas practicas
- Consultas preparadas en todo el DAO (sin inyeccion SQL).
- Datos del formulario validados **antes** de convertirlos a numeros; mensajes de error en el formulario.
- Salida escapada en las JSP (`Html.esc`) contra XSS.
- Credenciales de la base de datos fuera del codigo y excluidas de Git.
- Las JSP viven en `WEB-INF`, solo se llega a ellas por el servlet.
- Errores de base de datos registrados en el log y pagina de error amigable.

## Pruebas
Resultados en `docs/PRUEBAS.md`: 25 pruebas HTTP contra la aplicacion desplegada (Tomcat + base de datos), todas aprobadas.
Capturas del navegador: carpeta `capturas/`.

## Artefactos del ciclo de software
CU03 (Gestion de inventario), historias HU016 y HU013 del backlog, y diagrama de clases (`docs/diagrama_clases.png`).
La version anterior del proyecto (Node.js + MongoDB) corresponde a otras evidencias y se conserva en su propio repositorio.
