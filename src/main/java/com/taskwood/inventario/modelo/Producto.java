package com.taskwood.inventario.modelo;

/** Modelo: representa una fila de la tabla productos (CU03 - Gestion de inventario). */
public class Producto {
    private int id;
    private String nombre;
    private String categoria;
    private int stock;
    private int minimo;

    public Producto() { }

    public Producto(int id, String nombre, String categoria, int stock, int minimo) {
        this.id = id;
        this.nombre = nombre;
        this.categoria = categoria;
        this.stock = stock;
        this.minimo = minimo;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }
    public int getMinimo() { return minimo; }
    public void setMinimo(int minimo) { this.minimo = minimo; }

    /** Regla del negocio: el producto esta en "Stock bajo" cuando stock <= minimo. */
    public boolean isStockBajo() { return stock <= minimo; }
}
