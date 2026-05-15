package com.example;

import java.util.Map;

// Clase cjeras.
// Implementa Runnable para ejecutarse en un hilo independiente y procesa la compra de un cliente de forma concurrente.

public class Cajera implements Runnable {
    private String nombre;
    private ClienteProducto cliente;
    

    /**
     * Constructor de la cajera.
     * @param nombre Nombre de la cajera
     * @param cliente ClienteProducto a atender
     */
    public Cajera(String nombre, ClienteProducto cliente) {
        this.nombre = nombre;
        this.cliente = cliente;
    }

    /**
     * Metodo run que ejecuta el proceso de cobro en un hilo separado.
     * Escanea todos los productos del cliente y calcula el tiempo total.
     */
    @Override
    public void run() {
        long inicio = System.currentTimeMillis();
        StringBuilder reporte = new StringBuilder();
        
        reporte.append("\n CAJERA [").append(nombre).append("] INICIA ATENCION: ").append(cliente.getNombre().toUpperCase()).append("\n");
        reporte.append("    Productos en carrito: ").append(cliente.getCantidadProductos()).append("\n");
        reporte.append("   ").append("─".repeat(50)).append("\n");

        for (Map.Entry<Producto, Integer> entry : cliente.getCarrito().entrySet()) {
            Producto producto = entry.getKey();
            int cantidad = entry.getValue();
            
            double precioTotalProducto = producto.getPrecio() * cantidad;
            int tiempoTotalEscaneo = producto.getTiempoEscaneo() * cantidad;

            reporte.append("    Escaneando: ").append(cantidad).append("x ").append(producto.getNombre()).append("\n");
            reporte.append("    Precio: $").append(String.format("%.2f", precioTotalProducto))
                   .append(" | Tiempo: ").append(tiempoTotalEscaneo).append(" ms\n");
            
            try {
                // Simular el tiempo de escaneo del producto agrupado (Concurrencia)
                Thread.sleep(tiempoTotalEscaneo);
                
                
            } catch (InterruptedException e) {
                reporte.append("    Proceso interrumpido para: ").append(producto.getNombre()).append("\n");
                Thread.currentThread().interrupt();
                break;
            }
            
            // Registrar el producto procesado en el log del cliente para el reporte final
            cliente.agregarLog(cantidad + "x " + producto.getNombre() + " - $" + 
                             String.format("%.2f", precioTotalProducto) + 
                             " (" + tiempoTotalEscaneo + " ms)");
        }

        long fin = System.currentTimeMillis();
        long tiempoTotal = fin - inicio;
        cliente.setTiempoTotalCobro(tiempoTotal);

        reporte.append("   ").append("─".repeat(50)).append("\n");
        reporte.append("    COMPRA FINALIZADA\n");
        reporte.append("    TOTAL A PAGAR: $").append(String.format("%.2f", cliente.getTotalCompra())).append("\n");
        reporte.append("    TIEMPO TOTAL: ").append(tiempoTotal).append(" ms\n");
        
        // Bloque sincronizado para garantizar que la salida en la terminal no se intercale
        synchronized (System.out) {
            System.out.print(reporte.toString());
        }
    }
}