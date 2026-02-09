-- MySQL Database Initialization Script
-- Database: order_db
-- Table: orders, order_items, inventory

-- Create database if not exists
CREATE DATABASE IF NOT EXISTS order_db;
USE order_db;

-- Create orders table
CREATE TABLE IF NOT EXISTS orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_number VARCHAR(50) NOT NULL UNIQUE,
    customer_id VARCHAR(50) NOT NULL,
    customer_name VARCHAR(100) NOT NULL,
    customer_email VARCHAR(100) NOT NULL,
    total_amount DECIMAL(10, 2) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_order_number (order_number),
    INDEX idx_customer_id (customer_id),
    INDEX idx_status (status)
);

-- Create order_items table (for embedded items)
CREATE TABLE IF NOT EXISTS order_items (
    order_id BIGINT NOT NULL,
    product_id VARCHAR(50) NOT NULL,
    product_name VARCHAR(200) NOT NULL,
    quantity INT NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    subtotal DECIMAL(10, 2) NOT NULL,
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    INDEX idx_product_id (product_id)
);

-- Create inventory table
CREATE TABLE IF NOT EXISTS inventory (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id VARCHAR(50) NOT NULL UNIQUE,
    product_name VARCHAR(200) NOT NULL,
    description TEXT,
    quantity INT NOT NULL DEFAULT 0,
    price DECIMAL(10, 2) NOT NULL,
    category VARCHAR(100) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_product_id (product_id),
    INDEX idx_category (category)
);

-- Insert sample inventory data
INSERT INTO inventory (product_id, product_name, description, quantity, price, category) VALUES
('PROD-001', 'Laptop Computer', 'High-performance laptop with 16GB RAM', 50, 999.99, 'Electronics'),
('PROD-002', 'Wireless Mouse', 'Ergonomic wireless mouse', 100, 29.99, 'Electronics'),
('PROD-003', 'Mechanical Keyboard', 'RGB mechanical keyboard', 75, 149.99, 'Electronics'),
('PROD-004', 'Monitor 27 inch', '4K UHD monitor', 30, 399.99, 'Electronics'),
('PROD-005', 'USB-C Cable', 'High-speed USB-C cable', 200, 19.99, 'Accessories');

-- Insert sample order data
INSERT INTO orders (order_number, customer_id, customer_name, customer_email, total_amount, status) VALUES
('ORD-001', 'CUST-001', 'John Doe', 'john.doe@example.com', 1029.98, 'CONFIRMED'),
('ORD-002', 'CUST-002', 'Jane Smith', 'jane.smith@example.com', 179.98, 'PENDING');

-- Insert sample order items
INSERT INTO order_items (order_id, product_id, product_name, quantity, price, subtotal) VALUES
(1, 'PROD-001', 'Laptop Computer', 1, 999.99, 999.99),
(1, 'PROD-002', 'Wireless Mouse', 1, 29.99, 29.99),
(2, 'PROD-003', 'Mechanical Keyboard', 1, 149.99, 149.99),
(2, 'PROD-002', 'Wireless Mouse', 1, 29.99, 29.99);
