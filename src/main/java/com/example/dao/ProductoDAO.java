package com.example.dao;

import com.example.Producto;
import com.example.db.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

public class ProductoDAO {

    
     // Obtener el catalogo completo de productos desde la base de datos MySQL.
     // @return el mapa con los productos, donde la clave es el codigo.
     //
    public Map<String, Producto> obtenerCatalogo() {
        Map<String, Producto> catalogo = new HashMap<>();
        String sql = "SELECT codigo, nombre, precio, tiempo_escaneo FROM productos";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                String codigo = rs.getString("codigo");
                String nombre = rs.getString("nombre");
                double precio = rs.getDouble("precio");
                int tiempoEscaneo = rs.getInt("tiempo_escaneo");

                Producto producto = new Producto(codigo, nombre, precio, tiempoEscaneo);
                catalogo.put(codigo, producto);
            }

        } catch (SQLException e) {
            System.err.println("Error al obtener los productos de la base de datos: " + e.getMessage());
            System.err.println("Asegurese de que la base de datos 'supermercadoIU' exista y el servidor MySQL este en ejecucion.");
        }

        return catalogo;
    }
}
