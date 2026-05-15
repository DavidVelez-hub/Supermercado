package com.example;

/**
 * Clase que representa un producto del supermercado.
 * Incluye nombre, precio y tiempo de escaneo en milisegundos.
 */
public class Producto {
    private String codigo;
    private String nombre;
    private double precio;
    private int tiempoEscaneo;

    /**
     * Constructor del producto.
     * @param codigo Codigo identificador
     * @param nombre Nombre del producto
     * @param precio Precio del producto
     * @param tiempoEscaneo Tiempo en milisegundos que toma escanear el producto
     */
    public Producto(String codigo, String nombre, double precio, int tiempoEscaneo) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.precio = precio;
        this.tiempoEscaneo = tiempoEscaneo;
    }

    /**
     * @return Codigo identificador del producto
     */
    public String getCodigo() {
        return codigo;
    }

    /**
     * @return Nombre descriptivo del producto
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * @return Precio unitario del producto
     */
    public double getPrecio() {
        return precio;
    }

    /**
     * @return Tiempo que tarda en procesarse este producto (ms)
     */
    public int getTiempoEscaneo() {
        return tiempoEscaneo;
    }

    /**
     * @return Representacion en texto del producto (Nombre y Precio)
     */
    @Override
    public String toString() {
        return nombre + " - $" + String.format("%.2f", precio);
    }
}