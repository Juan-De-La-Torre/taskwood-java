package com.taskwood.inventario.util;

/** Escapa texto antes de imprimirlo en una pagina JSP (previene XSS). */
public final class Html {
    private Html() { }

    public static String esc(Object valor) {
        if (valor == null) {
            return "";
        }
        return valor.toString()
                .replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }
}
