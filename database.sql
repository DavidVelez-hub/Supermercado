-- Crear base de datos
CREATE DATABASE IF NOT EXISTS supermercadoIU;
USE supermercadoIU;

-- Crear usuario especifico para la aplicacion
-- (Ejecuta estas lineas en MySQL Workbench si el usuario no existe)
CREATE USER IF NOT EXISTS 'adminIU'@'localhost' IDENTIFIED BY 'passwordIU123';
GRANT ALL PRIVILEGES ON supermercadoIU.* TO 'adminIU'@'localhost';
FLUSH PRIVILEGES;

-- Eliminar tabla si existe para recrearla
DROP TABLE IF EXISTS productos;

CREATE TABLE productos (
    codigo VARCHAR(10) PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL,
    precio DECIMAL(10,2) NOT NULL,
    tiempo_escaneo INT NOT NULL
);

INSERT INTO productos (codigo, nombre, precio, tiempo_escaneo) VALUES
('1', 'Leche Entera 1L', 2500.00, 300),
('2', 'Pan Integral', 1800.00, 200),
('3', 'Arroz 1kg', 4200.00, 400),
('4', 'Aceite 1L', 7500.00, 350),
('5', 'Manzanas x kg', 3200.00, 250),
('6', 'Detergente 500ml', 8900.00, 500),
('7', 'Huevos x12', 6500.00, 300),
('8', 'Cafe 250g', 5200.00, 280),
('9', 'Azucar 1kg', 2800.00, 250),
('10', 'Jabon de bano', 1500.00, 200);
