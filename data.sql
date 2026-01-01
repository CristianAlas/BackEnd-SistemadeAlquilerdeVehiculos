-- =====================================================
-- Script SQL para inicializar base de datos

-- Crear base de datos
CREATE DATABASE IF NOT EXISTS car_rental_db
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE car_rental_db;

-- Insertar categorías iniciales
INSERT INTO categories (name, description, active, created_at, updated_at) VALUES
('SUV', 'Vehículos utilitarios deportivos', true, NOW(), NOW()),
('SEDAN', 'Vehículos sedán de 4 puertas', true, NOW(), NOW()),
('COUPE', 'Vehículos deportivos de 2 puertas', true, NOW(), NOW()),
('VAN', 'Vehículos tipo van para familias', true, NOW(), NOW()),
('TRUCK', 'Camionetas pickup', true, NOW(), NOW());

SELECT * FROM categories;

-- Insertar usuario admin (password: admin123)
INSERT INTO users (first_name, last_name, email, password, phone_number, role, enabled, 
                   account_non_expired, account_non_locked, credentials_non_expired, 
                   created_at, updated_at) 
VALUES ('Admin', 'Sistema', 'admin@carrental.com', 
        '$2a$10$8.UN7zVGTQXr/0Br0iKb3.VaLcRLfVqLW2qCCCkGQBN7YVWL7NE7W', 
        '555-0001', 'ADMIN', true, true, true, true, NOW(), NOW());
        
SELECT * FROM users;

-- Insertar usuario customer (password: customer123)
INSERT INTO users (first_name, last_name, email, password, phone_number, license_number, 
                   role, enabled, account_non_expired, account_non_locked, 
                   credentials_non_expired, created_at, updated_at) 
VALUES ('Juan', 'Pérez', 'juan@example.com', 
        '$2a$10$rLGFGxCy3gCnSqFqFXL0NeQQNZ6vVGO3vVXFvQNqE3VHa0GKOqKqW', 
        '555-0002', 'DL123456', 'CUSTOMER', true, true, true, true, NOW(), NOW());

-- Insertar vehículos de ejemplo
INSERT INTO vehicles (brand, model, year, license_plate, color, price_per_day, status, 
                      mileage, seats, transmission, fuel_type, category_id, 
                      created_at, updated_at) 
VALUES 
('Toyota', 'RAV4', 2023, 'ABC-123', 'Blanco', 65.00, 'AVAILABLE', 
 15000, 5, 'AUTOMATIC', 'GASOLINE', 1, NOW(), NOW()),
 
('Honda', 'Accord', 2022, 'DEF-456', 'Negro', 55.00, 'AVAILABLE', 
 20000, 5, 'AUTOMATIC', 'GASOLINE', 2, NOW(), NOW()),
 
('Ford', 'Mustang', 2024, 'GHI-789', 'Rojo', 120.00, 'AVAILABLE', 
 5000, 4, 'MANUAL', 'GASOLINE', 3, NOW(), NOW()),
 
('Chevrolet', 'Suburban', 2023, 'JKL-012', 'Gris', 95.00, 'AVAILABLE', 
 18000, 8, 'AUTOMATIC', 'GASOLINE', 4, NOW(), NOW());
 
 SELECT * FROM vehicles;