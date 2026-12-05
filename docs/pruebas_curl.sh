#!/bin/bash
B=http://localhost:8080/taskwood-web/productos
J=/tmp/jar.txt; rm -f $J
db(){ mysql -utaskwood -pClaveDePrueba123 -h127.0.0.1 -N -e "$1" taskwood; }
ok(){ echo "[OK]  $1"; }; fail(){ echo "[FALLA] $1"; }
chk(){ if [ "$2" = "$3" ]; then ok "$1 (esperado=$3, obtenido=$2)"; else fail "$1 (esperado=$3, obtenido=$2)"; fi; }

echo "== P01 LISTAR (GET /productos)"
chk "codigo HTTP" "$(curl -s -o /dev/null -w '%{http_code}' $B)" 200
chk "filas en BD" "$(db 'SELECT COUNT(*) FROM productos')" 4

echo "== P02 REGISTRAR valido (POST accion=registrar)"
chk "redireccion PRG" "$(curl -s -c $J -b $J -o /dev/null -w '%{http_code}' -d 'accion=registrar&nombre=Lija%20grano%20120&categoria=Acabados&stock=40&minimo=10' $B)" 302
chk "mensaje flash" "$(curl -s -c $J -b $J $B | grep -c 'Producto registrado correctamente')" 1
chk "fila guardada en BD" "$(db "SELECT COUNT(*) FROM productos WHERE nombre='Lija grano 120' AND stock=40")" 1
ID=$(db "SELECT id FROM productos WHERE nombre='Lija grano 120'")

echo "== P03 VALIDACION (datos invalidos no llegan a la BD)"
R=$(curl -s -o /tmp/val.html -w '%{http_code}' -d 'accion=registrar&nombre=&categoria=Hackeo&stock=abc&minimo=-5' $B)
chk "vuelve al formulario" "$R" 200
chk "errores mostrados (4 validaciones)" "$(grep -o -E 'El nombre es obligatorio|Seleccione una categoria valida|El stock debe ser un numero entero|El stock minimo no puede ser negativo' /tmp/val.html | wc -l)" 4
echo "     mensajes: $(grep -o -E 'El nombre es obligatorio|Seleccione una categoria valida|El stock debe ser un numero entero|El stock minimo no puede ser negativo' /tmp/val.html | tr '\n' '|')"
chk "BD sin cambios" "$(db 'SELECT COUNT(*) FROM productos')" 5

echo "== P04 BUSCAR (GET ?buscar=)"
chk "coincidencias 'tablero'" "$(curl -s "$B?buscar=tablero" | grep -c 'Tablero MDF 15mm')" 1
chk "no coincide con otros" "$(curl -s "$B?buscar=tablero" | grep -c 'Bisagra')" 0

echo "== P05 EDITAR (GET ?accion=editar&id=)"
chk "formulario precargado" "$(curl -s "$B?accion=editar&id=$ID" | grep -c 'Lija grano 120')" 1

echo "== P06 ACTUALIZAR (POST accion=actualizar)"
chk "redireccion" "$(curl -s -c $J -b $J -o /dev/null -w '%{http_code}' -d "accion=actualizar&id=$ID&nombre=Lija%20grano%20220&categoria=Acabados&stock=7&minimo=10" $B)" 302
chk "mensaje flash" "$(curl -s -c $J -b $J $B | grep -c 'Producto actualizado correctamente')" 1
chk "BD actualizada" "$(db "SELECT CONCAT(nombre,'|',stock) FROM productos WHERE id=$ID")" "Lija grano 220|7"
chk "alerta de stock bajo (Tablero 4<5, Colchon 3<=3, Lija 7<10)" "$(curl -s $B | grep -c 'Stock bajo')" 3

echo "== P07 ELIMINAR seguro"
chk "pantalla de confirmacion (GET)" "$(curl -s -o /dev/null -w '%{http_code}' "$B?accion=confirmar&id=$ID")" 200
curl -s -o /dev/null "$B?accion=eliminar&id=$ID"
chk "GET accion=eliminar NO borra" "$(db "SELECT COUNT(*) FROM productos WHERE id=$ID")" 1
chk "POST eliminar redirige" "$(curl -s -c $J -b $J -o /dev/null -w '%{http_code}' -d "accion=eliminar&id=$ID" $B)" 302
chk "mensaje flash" "$(curl -s -c $J -b $J $B | grep -c 'Producto eliminado correctamente')" 1
chk "fila eliminada en BD" "$(db "SELECT COUNT(*) FROM productos WHERE id=$ID")" 0

echo "== P08 ERRORES Y SEGURIDAD"
chk "id inexistente -> redirige" "$(curl -s -o /dev/null -w '%{http_code}' "$B?accion=editar&id=99999")" 302
chk "id no numerico -> redirige" "$(curl -s -o /dev/null -w '%{http_code}' "$B?accion=editar&id=abc")" 302
chk "accion POST invalida -> 400" "$(curl -s -o /dev/null -w '%{http_code}' -d 'accion=borrartodo' $B)" 400
curl -s -o /dev/null --get --data-urlencode "buscar=' OR '1'='1" $B
chk "SQL injection en buscar no rompe (200)" "$(curl -s -o /dev/null -w '%{http_code}' --get --data-urlencode "buscar=' OR '1'='1" $B)" 200
chk "SQL injection no devuelve todo" "$(curl -s --get --data-urlencode "buscar=' OR '1'='1" $B | grep -c 'Tablero MDF')" 0
curl -s -o /dev/null -d 'accion=registrar&nombre=%3Cscript%3Ealert(1)%3C%2Fscript%3E&categoria=Madera&stock=1&minimo=1' $B
chk "XSS escapado en el listado" "$(curl -s $B | grep -c '<script>alert(1)</script>')" 0
chk "XSS guardado como texto escapado" "$(curl -s $B | grep -c '&lt;script&gt;')" 1
db "DELETE FROM productos WHERE nombre LIKE '%script%'"
chk "JSP no accesibles directo (WEB-INF)" "$(curl -s -o /dev/null -w '%{http_code}' http://localhost:8080/taskwood-web/WEB-INF/vistas/productos.jsp)" 404
