-- =====================================================
-- MySQL Database Setup Script for Dual DB Order Service
-- Database: order_db
-- Tables: orders, order_items, inventory
-- =====================================================

-- Step 1: Create Database
-- =====================================================
CREATE DATABASE IF NOT EXISTS order_db
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE order_db;

-- Step 2: Create Tables
-- =====================================================

-- Orders Table
-- =====================================================
CREATE TABLE IF NOT EXISTS orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_number VARCHAR(50) NOT NULL UNIQUE COMMENT 'Unique order identifier',
    customer_id VARCHAR(50) NOT NULL COMMENT 'Customer identifier',
    customer_name VARCHAR(100) NOT NULL COMMENT 'Customer full name',
    customer_email VARCHAR(100) NOT NULL COMMENT 'Customer email address',
    total_amount DECIMAL(10, 2) NOT NULL COMMENT 'Total order amount',
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT 'Order status: PENDING, CONFIRMED, SHIPPED, DELIVERED, CANCELLED',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT 'Order creation timestamp',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Order last update timestamp',
    
    -- Indexes for better query performance
    INDEX idx_order_number (order_number),
    INDEX idx_customer_id (customer_id),
    INDEX idx_status (status),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Orders table';

-- Order Items Table (Embedded items for orders)
-- =====================================================
CREATE TABLE IF NOT EXISTS order_items (
    order_id BIGINT NOT NULL COMMENT 'Reference to orders table',
    product_id VARCHAR(50) NOT NULL COMMENT 'Product identifier',
    product_name VARCHAR(200) NOT NULL COMMENT 'Product name',
    quantity INT NOT NULL COMMENT 'Quantity ordered',
    price DECIMAL(10, 2) NOT NULL COMMENT 'Unit price',
    subtotal DECIMAL(10, 2) NOT NULL COMMENT 'Line item total (quantity * price)',
    
    -- Foreign key constraint
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    
    -- Indexes
    INDEX idx_order_id (order_id),
    INDEX idx_product_id (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Order items table';

-- Inventory Table
-- =====================================================
CREATE TABLE IF NOT EXISTS inventory (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id VARCHAR(50) NOT NULL UNIQUE COMMENT 'Unique product identifier',
    product_name VARCHAR(200) NOT NULL COMMENT 'Product name',
    description TEXT COMMENT 'Product description',
    quantity INT NOT NULL DEFAULT 0 COMMENT 'Available quantity in stock',
    price DECIMAL(10, 2) NOT NULL COMMENT 'Product unit price',
    category VARCHAR(100) NOT NULL COMMENT 'Product category',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT 'Record creation timestamp',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Record last update timestamp',
    
    -- Indexes
    INDEX idx_product_id (product_id),
    INDEX idx_category (category),
    INDEX idx_quantity (quantity)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Inventory table';

-- Step 3: Insert Sample Data
-- =====================================================

-- Clear existing data (optional - comment out if you want to keep existing data)
-- TRUNCATE TABLE order_items;
-- TRUNCATE TABLE orders;
-- TRUNCATE TABLE inventory;

-- Insert Inventory Sample Data
-- =====================================================
INSERT INTO inventory (product_id, product_name, description, quantity, price, category) VALUES
('PROD-001', 'Laptop Computer', 'High-performance laptop with 16GB RAM, 512GB SSD, Intel i7 processor', 50, 999.99, 'Electronics'),
('PROD-002', 'Wireless Mouse', 'Ergonomic wireless mouse with 2.4GHz connectivity', 100, 29.99, 'Electronics'),
('PROD-003', 'Mechanical Keyboard', 'RGB mechanical keyboard with Cherry MX switches', 75, 149.99, 'Electronics'),
('PROD-004', 'Monitor 27 inch', '4K UHD monitor with HDR support, 144Hz refresh rate', 30, 399.99, 'Electronics'),
('PROD-005', 'USB-C Cable', 'High-speed USB-C cable, 6ft length, supports fast charging', 200, 19.99, 'Accessories'),
('PROD-006', 'Webcam HD', '1080p HD webcam with built-in microphone', 60, 79.99, 'Electronics'),
('PROD-007', 'Desk Lamp', 'LED desk lamp with adjustable brightness and color temperature', 45, 49.99, 'Accessories'),
('PROD-008', 'Laptop Stand', 'Aluminum laptop stand with adjustable height and ventilation', 35, 39.99, 'Accessories');

-- Insert Orders Sample Data
-- =====================================================
INSERT INTO orders (order_number, customer_id, customer_name, customer_email, total_amount, status) VALUES
('ORD-001', 'CUST-001', 'John Doe', 'john.doe@example.com', 1029.98, 'CONFIRMED'),
('ORD-002', 'CUST-002', 'Jane Smith', 'jane.smith@example.com', 179.98, 'PENDING'),
('ORD-003', 'CUST-003', 'Robert Johnson', 'robert.johnson@example.com', 449.98, 'SHIPPED'),
('ORD-004', 'CUST-001', 'John Doe', 'john.doe@example.com', 89.98, 'DELIVERED');

-- Insert Order Items Sample Data
-- =====================================================
-- Order ORD-001: Laptop + Mouse
INSERT INTO order_items (order_id, product_id, product_name, quantity, price, subtotal) VALUES
(1, 'PROD-001', 'Laptop Computer', 1, 999.99, 999.99),
(1, 'PROD-002', 'Wireless Mouse', 1, 29.99, 29.99);

-- Order ORD-002: Keyboard + Mouse
INSERT INTO order_items (order_id, product_id, product_name, quantity, price, subtotal) VALUES
(2, 'PROD-003', 'Mechanical Keyboard', 1, 149.99, 149.99),
(2, 'PROD-002', 'Wireless Mouse', 1, 29.99, 29.99);

-- Order ORD-003: Monitor + Cable
INSERT INTO order_items (order_id, product_id, product_name, quantity, price, subtotal) VALUES
(3, 'PROD-004', 'Monitor 27 inch', 1, 399.99, 399.99),
(3, 'PROD-005', 'USB-C Cable', 1, 19.99, 19.99),
(3, 'PROD-008', 'Laptop Stand', 1, 39.99, 39.99);

-- Order ORD-004: Webcam + Lamp
INSERT INTO order_items (order_id, product_id, product_name, quantity, price, subtotal) VALUES
(4, 'PROD-006', 'Webcam HD', 1, 79.99, 79.99),
(4, 'PROD-007', 'Desk Lamp', 1, 49.99, 49.99);

-- Step 4: Verify Data
-- =====================================================
SELECT 'Inventory Records:' AS '';
SELECT COUNT(*) AS total_inventory_items FROM inventory;

SELECT 'Order Records:' AS '';
SELECT COUNT(*) AS total_orders FROM orders;

SELECT 'Order Items Records:' AS '';
SELECT COUNT(*) AS total_order_items FROM order_items;

-- Display sample data
SELECT 'Sample Inventory Data:' AS '';
SELECT * FROM inventory LIMIT 5;

SELECT 'Sample Orders Data:' AS '';
SELECT o.id, o.order_number, o.customer_name, o.total_amount, o.status, COUNT(oi.product_id) AS item_count
FROM orders o
LEFT JOIN order_items oi ON o.id = oi.order_id
GROUP BY o.id
LIMIT 5;

-- =====================================================
-- Sample Queries for Testing
-- =====================================================

-- Query 1: Get all orders with their items
-- SELECT o.*, oi.product_id, oi.product_name, oi.quantity, oi.price, oi.subtotal
-- FROM orders o
-- LEFT JOIN order_items oi ON o.id = oi.order_id
-- ORDER BY o.created_at DESC;

-- Query 2: Get inventory by category
-- SELECT * FROM inventory WHERE category = 'Electronics';

-- Query 3: Get low stock items (quantity < 50)
-- SELECT * FROM inventory WHERE quantity < 50 ORDER BY quantity ASC;

-- Query 4: Get orders by status
-- SELECT * FROM orders WHERE status = 'PENDING';

-- Query 5: Get customer order history
-- SELECT o.*, COUNT(oi.product_id) AS item_count
-- FROM orders o
-- LEFT JOIN order_items oi ON o.id = oi.order_id
-- WHERE o.customer_id = 'CUST-001'
-- GROUP BY o.id;

-- =====================================================
-- Script completed successfully!
-- =====================================================
