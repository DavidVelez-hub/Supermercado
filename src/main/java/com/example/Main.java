package com.example;

import com.example.dao.ProductoDAO;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class Main {
    private static Map<String, Producto> catalogo;
    private static Scanner scanner;

    public static void main(String[] args) {
        scanner = new Scanner(System.in);
        inicializarCatalogo();
        
        if (catalogo == null || catalogo.isEmpty()) {
            System.out.println(" [!] No se pudo cargar el catalogo desde la base de datos.");
            System.out.println(" Asegurate de crear la base de datos 'supermercadoIU' y ejecutar el script SQL.");
            return;
        }

        System.out.println("╔═══════════════════════════════════════════════════════╗");
        System.out.println("║   SIMULADOR DE COBRO - SUPERMERCADO CONCURRENTE       ║");
        System.out.println("║         IUDigital de Antioquia - EA2 2026             ║");
        System.out.println("╚═══════════════════════════════════════════════════════╝");
        System.out.println();

        System.out.print(" ¿Cuantas cajeras desea abrir para esta simulacion?: ");
        int numCajerasDeseadas = 4;
        try {
            numCajerasDeseadas = Integer.parseInt(scanner.nextLine().trim());
            if (numCajerasDeseadas <= 0) {
                System.out.println(" Cantidad invalida. Se abriran 4 cajeras por defecto.");
                numCajerasDeseadas = 4;
            }
        } catch (NumberFormatException e) {
            System.out.println(" Cantidad invalida. Se abriran 4 cajeras por defecto.");
        }

        List<ClienteProducto> clientes = new ArrayList<>();
        int numeroCliente = 1;

        // Registrar clientes y sus productos mediante terminal
        while (true) {
            System.out.println("\n REGISTRAR CLIENTE #" + numeroCliente);
            System.out.println("─".repeat(60));
            System.out.print(" Ingrese CC del cliente (o 'salir' para terminar): ");
            String nombre = scanner.nextLine().trim();

            if (nombre.equalsIgnoreCase("salir")) {
                break;
            }

            if (nombre.isEmpty()) {
                System.out.println("  La CC no puede estar vacia.");
                continue;
            }

            ClienteProducto cliente = new ClienteProducto(nombre);
            cliente = registrarProductosClienteProducto(cliente);

            if (cliente.getCantidadProductos() > 0) {
                clientes.add(cliente);
                System.out.println(" Cliente registrado exitosamente.");
                numeroCliente++;
            } else {
                System.out.println("  El cliente no tiene productos. No se registrara.");
            }
        }

        if (clientes.isEmpty()) {
            System.out.println("\n No hay clientes registrados. Finalizando programa.");
            scanner.close();
            return;
        }

        // Procesar clientes concurrentemente usando ExecutorService
        procesarClienteProductosConcurrentemente(clientes, numCajerasDeseadas);

        // Mostrar reporte final detallado
        mostrarReporteFinal(clientes);

        scanner.close();
        System.out.println("\n SIMULACION FINALIZADA EXITOSAMENTE");
    }

    
     // Carga el catalogo de productos desde la base de datos MySQL e inicializa la estructura si es la primera vez.
     
    private static void inicializarCatalogo() {
        // Inicializar base de datos y tabla si no existen
        com.example.db.DatabaseConnection.inicializarBaseDeDatos();
        ProductoDAO productoDAO = new ProductoDAO();
        
    
        
        catalogo = productoDAO.obtenerCatalogo();
    }

    /**
     * Permite la entrada de productos por terminal para un cliente especifico.
     * @param cliente El objeto cliente al que se le asignaran los productos
     * @return El objeto cliente actualizado
     */
    private static ClienteProducto registrarProductosClienteProducto(ClienteProducto cliente) {
        System.out.println(" ESCANEE LOS PRODUCTOS DEL CLIENTE");
        System.out.println(" (Ingrese el codigo del producto o 'fin' para terminar)");

        while (true) {
            System.out.print("\n Codigo del producto: ");
            String codigo = scanner.nextLine().trim();

            if (codigo.equalsIgnoreCase("fin")) {
                break;
            }

            Producto producto = catalogo.get(codigo);
            if (producto != null) {
                System.out.print(" Cantidad: ");
                int cantidad = 1;
                String cantStr = scanner.nextLine().trim();
                if (!cantStr.isEmpty()) {
                    try {
                        cantidad = Integer.parseInt(cantStr);
                        if (cantidad <= 0) {
                            System.out.println(" Cantidad debe ser mayor a 0. Se asumira 1.");
                            cantidad = 1;
                        }
                    } catch (NumberFormatException e) {
                        System.out.println(" Cantidad invalida. Se asumira 1.");
                    }
                }
                
                cliente.agregarProducto(producto, cantidad);
                
                System.out.println(" OK -> Agregado: " + cantidad + "x " + producto.getNombre() + 
                                 " - Total: $" + String.format("%.2f", producto.getPrecio() * cantidad));
            } else {
                System.out.println(" Codigo invalido. Intente nuevamente.");
            }
        }

        System.out.println("\n Total productos en carrito: " + cliente.getCantidadProductos());
        System.out.println(" Total a pagar: $" + String.format("%.2f", cliente.getTotalCompra()));

        return cliente;
    }

    /**
     * Maneja la ejecucion concurrente de las cajeras usando un pool de hilos.
     * @param clientes Lista de clientes a ser atendidos
     * @param numCajerasDeseadas Numero maximo de hilos (cajeras) simultaneos
     */
    private static void procesarClienteProductosConcurrentemente(List<ClienteProducto> clientes, int numCajerasDeseadas) {
        int numCajeras = Math.min(clientes.size(), numCajerasDeseadas);
        ExecutorService executor = Executors.newFixedThreadPool(numCajeras);

        System.out.println("\n╔═══════════════════════════════════════════════════════╗");
        System.out.println("║           INICIANDO PROCESO DE COBRO                  ║");
        System.out.println("║         Cajeras disponibles: " + numCajeras + "                        ║");
        System.out.println("╚═══════════════════════════════════════════════════════╝\n");

        long inicioSistema = System.currentTimeMillis();

        // Crear y enviar tareas para cada cliente (Cada cliente es atendido por una cajera)
        for (int i = 0; i < clientes.size(); i++) {
            String nombreCajera = "CAJA-" + (i % numCajeras + 1);
            Cajera cajera = new Cajera(nombreCajera, clientes.get(i));
            executor.execute(cajera);
        }

        // Cerrar el executor y esperar a que terminen todos los hilos
        executor.shutdown();
        try {
            if (!executor.awaitTermination(5, TimeUnit.MINUTES)) {
                System.out.println(" Tiempo de espera agotado. Forzando cierre...");
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }

        long finSistema = System.currentTimeMillis();
        long tiempoTotalSistema = finSistema - inicioSistema;

        System.out.println("\n TIEMPO TOTAL DEL SISTEMA: " + tiempoTotalSistema + " ms (" + 
                          (tiempoTotalSistema / 1000.0) + " segundos)");
    }

    /**
     * Genera un reporte detallado en consola con los resultados de la simulacion.
     * @param clientes Lista de clientes ya procesados
     */
    private static void mostrarReporteFinal(List<ClienteProducto> clientes) {
        System.out.println("\n╔═══════════════════════════════════════════════════════╗");
        System.out.println("║                  COLILLA DE PAGO                      ║");
        System.out.println("╚═══════════════════════════════════════════════════════╝\n");

        int clienteNum = 1;
        for (ClienteProducto cliente : clientes) {
            System.out.println(" CLIENTE #" + clienteNum + ": " + cliente.getNombre().toUpperCase());
            System.out.println("─".repeat(60));
            System.out.println(" Productos comprados: " + cliente.getCantidadProductos());
            System.out.println(" Total a pagar: $" + String.format("%.2f", cliente.getTotalCompra()));
            System.out.println(" Tiempo de cobro: " + cliente.getTiempoTotalCobro() + " ms");
            System.out.println("\n DETALLE DE PRODUCTOS PROCESADOS:");
            
            for (String log : cliente.getLogProcesamiento()) {
                System.out.println("   " + log);
            }
            System.out.println("\n" + "═".repeat(60) + "\n");
            clienteNum++;
        }

        System.out.println(" RESUMEN DE CONCURRENCIA:");
        System.out.println("   Total de clientes atendidos: " + clientes.size());
        System.out.println("   Cajeras utilizadas: " + Math.min(clientes.size(), 4));
        
        long tiempoPromedio = clientes.stream()
            .mapToLong(ClienteProducto::getTiempoTotalCobro)
            .sum() / clientes.size();
        System.out.println("   Tiempo promedio por cliente: " + tiempoPromedio + " ms");
    }
}