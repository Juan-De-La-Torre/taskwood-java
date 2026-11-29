package com.taskwood.inventario.util;

import com.taskwood.inventario.modelo.Producto;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Valida los datos del formulario (siempre llegan como texto) ANTES de convertirlos a numeros.
 * Si hay errores, la lista queda con los mensajes y el producto no debe guardarse.
 */
public class ValidadorProducto {
    public static final List<String> CATEGORIAS = Arrays.asList("Madera", "Herrajes", "Acabados", "Colchones");

    private final List<String> errores = new ArrayList<>();
    private final Producto producto = new Producto();

    public ValidadorProducto(String nombre, String categoria, String stock, String minimo) {
        String n = nombre == null ? "" : nombre.trim();
        if (n.isEmpty()) {
            errores.add("El nombre es obligatorio.");
        } else if (n.length() > 120) {
            errores.add("El nombre no puede superar 120 caracteres.");
        }
        producto.setNombre(n);

        if (categoria == null || !CATEGORIAS.contains(categoria)) {
            errores.add("Seleccione una categoria valida: " + String.join(", ", CATEGORIAS) + ".");
        }
        producto.setCategoria(categoria);

        Integer s = entero(stock, "El stock", errores);
        Integer m = entero(minimo, "El stock minimo", errores);
        if (s != null) {
            producto.setStock(s);
        }
        if (m != null) {
            producto.setMinimo(m);
        }
    }

    private static Integer entero(String texto, String campo, List<String> errores) {
        if (texto == null || texto.trim().isEmpty()) {
            errores.add(campo + " es obligatorio.");
            return null;
        }
        try {
            int v = Integer.parseInt(texto.trim());
            if (v < 0) {
                errores.add(campo + " no puede ser negativo.");
                return null;
            }
            return v;
        } catch (NumberFormatException e) {
            errores.add(campo + " debe ser un numero entero.");
            return null;
        }
    }

    public boolean esValido() { return errores.isEmpty(); }
    public List<String> getErrores() { return errores; }
    public Producto getProducto() { return producto; }

    /** Convierte el id recibido por GET/POST; devuelve -1 si no es un entero positivo. */
    public static int id(String texto) {
        try {
            int v = Integer.parseInt(texto == null ? "" : texto.trim());
            return v > 0 ? v : -1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
