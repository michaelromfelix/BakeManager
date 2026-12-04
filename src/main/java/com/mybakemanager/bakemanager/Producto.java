package com.mybakemanager.bakemanager;

public class Producto {
    private final int id; // el ID debe ser unico e inmutable
    private String nombre;
    private double precio;
    private String categoria;
    private int existencias;

    public Producto(int id, String nombre, double precio, String categoria, int existencias) {
        this.id = id;
        this.nombre = nombre;
        this.precio = precio;
        this.categoria = categoria;
        this.existencias = existencias;
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public double getPrecio() {
        return precio;
    }

    public String getCategoria() {
        return categoria;
    }

    public int getExistencias() {
        return existencias;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public void setExistencias(int existencias) {
        this.existencias = existencias;
    }

    @Override
    public String toString() {
        return id + "," + nombre + "," + precio + "," + categoria + "," + existencias;
    }
}