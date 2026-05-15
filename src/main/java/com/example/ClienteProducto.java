package com.example;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Clase cliente con su carrito de compras 
 * Registra productos, total de compra y tiempo de procesamiento.
 * Cumple con los requisitos de la rubrica EA2.
 */
public class ClienteProducto {
    private String nombre;
    private Map<Producto, Integer> carrito;
    private double totalCompra;
    private long tiempoTotalCobro;
    private List<String> logProcesamiento;

    /**
     * Constructor del cliente.
     * @param nombre Nombre del cliente
     */
    public ClienteProducto(String nombre) {
        this.nombre = nombre;
        this.carrito = new LinkedHashMap<>();
        this.logProcesamiento = new ArrayList<>();
        this.totalCompra = 0;
        this.tiempoTotalCobro = 0;
    }

    /**
     * @return Nombre o identificador (CC) del cliente
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * @return El mapa de productos y sus cantidades asociadas
     */
    public Map<Producto, Integer> getCarrito() {
        return carrito;
    }

    /**
     * Agrega un producto al carrito del cliente.
     * @param producto Producto a agregar
     * @param cantidad Cantidad del producto
     */
    public void agregarProducto(Producto producto, int cantidad) {
        this.carrito.put(producto, this.carrito.getOrDefault(producto, 0) + cantidad);
        this.totalCompra += (producto.getPrecio() * cantidad);
    }

    /**
     * @return El valor total monetario de la compra
     */
    public double getTotalCompra() {
        return totalCompra;
    }

    /**
     * @return El tiempo total que tomo procesar esta compra (ms)
     */
    public long getTiempoTotalCobro() {
        return tiempoTotalCobro;
    }

    /**
     * Establece el tiempo final de procesamiento.
     * @param tiempo Tiempo en milisegundos
     */
    public void setTiempoTotalCobro(long tiempo) {
        this.tiempoTotalCobro = tiempo;
    }

    /**
     * Agrega una linea de log para el reporte final.
     * @param log Mensaje de procesamiento
     */
    public void agregarLog(String log) {
        this.logProcesamiento.add(log);
    }

    /**
     * @return Lista de logs de procesamiento de cada producto
     */
    public List<String> getLogProcesamiento() {
        return logProcesamiento;
    }

    /**
     * Calcula la suma total de productos en el carrito.
     * @return Cantidad total de productos
     */
    public int getCantidadProductos() {
        return carrito.values().stream().mapToInt(Integer::intValue).sum();
    }
}
