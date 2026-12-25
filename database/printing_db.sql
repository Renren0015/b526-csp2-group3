-- Digital Printing Order and Costing System
-- Version 2 finished-solution database schema.
--
-- This uses printing_db_v2 so it can safely coexist with the Version 1
-- printing_db database. Importing this file recreates ONLY printing_db_v2.

CREATE DATABASE IF NOT EXISTS printing_db_v2
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_general_ci;

USE printing_db_v2;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS payments;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS service_options;
DROP TABLE IF EXISTS services;
DROP TABLE IF EXISTS customers;
DROP TABLE IF EXISTS users;
SET FOREIGN_KEY_CHECKS = 1;

-- Staff and owner accounts. Passwords must be stored as BCrypt hashes.
CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    role VARCHAR(10) NOT NULL DEFAULT 'STAFF',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    is_archived TINYINT(1) NOT NULL DEFAULT 0
);

-- Demo accounts:
-- owner / admin123
-- staff01 / staff123
INSERT INTO users (username, password, email, role)
VALUES
    ('owner', '$2a$10$1oo7a3DA5ohNcoWKd0VElu8flfMrSsgPBTfXrDME1DjEp.HSNxOw6', 'owner@example.com', 'ADMIN'),
    ('staff01', '$2a$10$CIgo564FeV/KRDnCPTXkieeKbKUxV7TGi0cTzhjb.lxhDUQ7AI6UG', 'staff01@example.com', 'STAFF');

CREATE TABLE customers (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    contact_number VARCHAR(20) DEFAULT NULL,
    is_archived TINYINT(1) NOT NULL DEFAULT 0
);

-- A service has a base selling price and base production cost.
CREATE TABLE services (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    base_price DECIMAL(10,2) NOT NULL,
    base_cost DECIMAL(10,2) NOT NULL,
    is_archived TINYINT(1) NOT NULL DEFAULT 0
);

-- Options are additional choices belonging to one service.
-- option_type must be SIZE, MATERIAL, or PRINT_TYPE.
CREATE TABLE service_options (
    id INT AUTO_INCREMENT PRIMARY KEY,
    service_id INT NOT NULL,
    option_type VARCHAR(20) NOT NULL,
    name VARCHAR(50) NOT NULL,
    add_price DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    add_cost DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    is_archived TINYINT(1) NOT NULL DEFAULT 0,
    CONSTRAINT fk_service_options_service
        FOREIGN KEY (service_id) REFERENCES services(id)
);

-- Orders store the final unit price/cost at the time the order was created.
-- This protects old orders when service prices are changed later.
CREATE TABLE orders (
    id INT AUTO_INCREMENT PRIMARY KEY,
    customer_id INT NOT NULL,
    user_id INT NOT NULL,
    service_id INT NOT NULL,
    size_option_id INT NOT NULL,
    material_option_id INT NOT NULL,
    print_option_id INT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL,
    unit_cost DECIMAL(10,2) NOT NULL,
    total_amount DECIMAL(10,2) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    is_archived TINYINT(1) NOT NULL DEFAULT 0,
    CONSTRAINT fk_orders_customer
        FOREIGN KEY (customer_id) REFERENCES customers(id),
    CONSTRAINT fk_orders_user
        FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_orders_service
        FOREIGN KEY (service_id) REFERENCES services(id),
    CONSTRAINT fk_orders_size_option
        FOREIGN KEY (size_option_id) REFERENCES service_options(id),
    CONSTRAINT fk_orders_material_option
        FOREIGN KEY (material_option_id) REFERENCES service_options(id),
    CONSTRAINT fk_orders_print_option
        FOREIGN KEY (print_option_id) REFERENCES service_options(id)
);

-- The balance is not stored. It is computed as:
-- total_amount - SUM(payments.amount)
CREATE TABLE payments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL,
    user_id INT NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    paid_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_payments_order
        FOREIGN KEY (order_id) REFERENCES orders(id),
    CONSTRAINT fk_payments_user
        FOREIGN KEY (user_id) REFERENCES users(id)
);

INSERT INTO services (id, name, base_price, base_cost)
VALUES
    (1, 'T-Shirt', 150.00, 100.00),
    (2, 'Mug', 150.00, 90.00),
    (3, 'Sticker', 3.00, 1.50);

INSERT INTO service_options
    (service_id, option_type, name, add_price, add_cost)
VALUES
    (1, 'SIZE', 'Large', 0.00, 0.00),
    (1, 'MATERIAL', 'Cotton', 0.00, 0.00),
    (1, 'PRINT_TYPE', 'DTF', 50.00, 30.00),
    (2, 'SIZE', '11oz', 0.00, 0.00),
    (2, 'MATERIAL', 'Ceramic', 0.00, 0.00),
    (2, 'PRINT_TYPE', 'Sublimation', 0.00, 0.00),
    (3, 'SIZE', '2x2 in', 0.00, 0.00),
    (3, 'MATERIAL', 'Vinyl', 0.00, 0.00),
    (3, 'PRINT_TYPE', 'Print and Cut', 0.00, 0.00);
