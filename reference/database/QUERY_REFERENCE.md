# Database Query Reference Guide

This document provides common queries for both MySQL and MongoDB that can be used for testing and verification.

## Table of Contents
1. [Inventory Queries](#inventory-queries)
2. [Order Queries](#order-queries)
3. [Analytics Queries](#analytics-queries)
4. [Data Maintenance](#data-maintenance)

---

## Inventory Queries

### Get All Inventory Items

**MySQL:**
```sql
SELECT * FROM inventory;
```

**MongoDB:**
```javascript
db.inventory.find({});
```

### Get Inventory by Product ID

**MySQL:**
```sql
SELECT * FROM inventory WHERE product_id = 'PROD-001';
```

**MongoDB:**
```javascript
db.inventory.findOne({ productId: "PROD-001" });
```

### Get Inventory by Category

**MySQL:**
```sql
SELECT * FROM inventory WHERE category = 'Electronics';
```

**MongoDB:**
```javascript
db.inventory.find({ category: "Electronics" });
```

### Get Low Stock Items (Quantity < 50)

**MySQL:**
```sql
SELECT * FROM inventory WHERE quantity < 50 ORDER BY quantity ASC;
```

**MongoDB:**
```javascript
db.inventory.find({ quantity: { $lt: 50 } }).sort({ quantity: 1 });
```

### Get Inventory by Price Range

**MySQL:**
```sql
SELECT * FROM inventory WHERE price BETWEEN 50 AND 200 ORDER BY price;
```

**MongoDB:**
```javascript
db.inventory.find({ price: { $gte: 50, $lte: 200 } }).sort({ price: 1 });
```

### Update Inventory Quantity

**MySQL:**
```sql
UPDATE inventory SET quantity = 45 WHERE product_id = 'PROD-001';
```

**MongoDB:**
```javascript
db.inventory.updateOne(
    { productId: "PROD-001" },
    { $set: { quantity: 45, updatedAt: new Date() } }
);
```

### Get Total Inventory Value

**MySQL:**
```sql
SELECT SUM(quantity * price) AS total_value FROM inventory;
```

**MongoDB:**
```javascript
db.inventory.aggregate([
    { $project: { value: { $multiply: ["$quantity", "$price"] } } },
    { $group: { _id: null, totalValue: { $sum: "$value" } } }
]);
```

---

## Order Queries

### Get All Orders

**MySQL:**
```sql
SELECT * FROM orders ORDER BY created_at DESC;
```

**MongoDB:**
```javascript
db.orders.find({}).sort({ createdAt: -1 });
```

### Get Order by Order Number

**MySQL:**
```sql
SELECT * FROM orders WHERE order_number = 'ORD-001';
```

**MongoDB:**
```javascript
db.orders.findOne({ orderNumber: "ORD-001" });
```

### Get Orders with Items (MySQL)

**MySQL:**
```sql
SELECT 
    o.id,
    o.order_number,
    o.customer_name,
    o.total_amount,
    o.status,
    oi.product_id,
    oi.product_name,
    oi.quantity,
    oi.price,
    oi.subtotal
FROM orders o
LEFT JOIN order_items oi ON o.id = oi.order_id
ORDER BY o.created_at DESC;
```

**MongoDB:**
```javascript
db.orders.find({}).pretty();
// Items are already embedded in MongoDB documents
```

### Get Orders by Status

**MySQL:**
```sql
SELECT * FROM orders WHERE status = 'PENDING';
```

**MongoDB:**
```javascript
db.orders.find({ status: "PENDING" });
```

### Get Orders by Customer ID

**MySQL:**
```sql
SELECT * FROM orders WHERE customer_id = 'CUST-001' ORDER BY created_at DESC;
```

**MongoDB:**
```javascript
db.orders.find({ customerId: "CUST-001" }).sort({ createdAt: -1 });
```

### Get Orders Containing Specific Product

**MySQL:**
```sql
SELECT DISTINCT o.*
FROM orders o
INNER JOIN order_items oi ON o.id = oi.order_id
WHERE oi.product_id = 'PROD-002';
```

**MongoDB:**
```javascript
db.orders.find({ "items.productId": "PROD-002" });
```

### Get Orders Created in Date Range

**MySQL:**
```sql
SELECT * FROM orders 
WHERE created_at BETWEEN '2024-01-20' AND '2024-01-25'
ORDER BY created_at DESC;
```

**MongoDB:**
```javascript
db.orders.find({
    createdAt: {
        $gte: ISODate("2024-01-20T00:00:00Z"),
        $lte: ISODate("2024-01-25T23:59:59Z")
    }
}).sort({ createdAt: -1 });
```

### Get Order Count by Status

**MySQL:**
```sql
SELECT status, COUNT(*) AS count 
FROM orders 
GROUP BY status;
```

**MongoDB:**
```javascript
db.orders.aggregate([
    { $group: { _id: "$status", count: { $sum: 1 } } },
    { $sort: { count: -1 } }
]);
```

---

## Analytics Queries

### Total Sales by Status

**MySQL:**
```sql
SELECT 
    status,
    COUNT(*) AS order_count,
    SUM(total_amount) AS total_sales,
    AVG(total_amount) AS avg_order_value
FROM orders
GROUP BY status
ORDER BY total_sales DESC;
```

**MongoDB:**
```javascript
db.orders.aggregate([
    {
        $group: {
            _id: "$status",
            orderCount: { $sum: 1 },
            totalSales: { $sum: "$totalAmount" },
            avgOrderValue: { $avg: "$totalAmount" }
        }
    },
    { $sort: { totalSales: -1 } }
]);
```

### Customer Order Summary

**MySQL:**
```sql
SELECT 
    customer_id,
    customer_name,
    customer_email,
    COUNT(*) AS total_orders,
    SUM(total_amount) AS total_spent,
    AVG(total_amount) AS avg_order_value
FROM orders
GROUP BY customer_id, customer_name, customer_email
ORDER BY total_spent DESC;
```

**MongoDB:**
```javascript
db.orders.aggregate([
    {
        $group: {
            _id: {
                customerId: "$customerId",
                customerName: "$customerName",
                customerEmail: "$customerEmail"
            },
            totalOrders: { $sum: 1 },
            totalSpent: { $sum: "$totalAmount" },
            avgOrderValue: { $avg: "$totalAmount" }
        }
    },
    { $sort: { totalSpent: -1 } }
]);
```

### Top Selling Products

**MySQL:**
```sql
SELECT 
    oi.product_id,
    oi.product_name,
    SUM(oi.quantity) AS total_quantity_sold,
    SUM(oi.subtotal) AS total_revenue
FROM order_items oi
GROUP BY oi.product_id, oi.product_name
ORDER BY total_revenue DESC
LIMIT 10;
```

**MongoDB:**
```javascript
db.orders.aggregate([
    { $unwind: "$items" },
    {
        $group: {
            _id: {
                productId: "$items.productId",
                productName: "$items.productName"
            },
            totalQuantitySold: { $sum: "$items.quantity" },
            totalRevenue: { $sum: "$items.subtotal" }
        }
    },
    { $sort: { totalRevenue: -1 } },
    { $limit: 10 }
]);
```

### Inventory Summary by Category

**MySQL:**
```sql
SELECT 
    category,
    COUNT(*) AS product_count,
    SUM(quantity) AS total_quantity,
    SUM(quantity * price) AS total_value,
    AVG(price) AS avg_price
FROM inventory
GROUP BY category
ORDER BY total_value DESC;
```

**MongoDB:**
```javascript
db.inventory.aggregate([
    {
        $group: {
            _id: "$category",
            productCount: { $sum: 1 },
            totalQuantity: { $sum: "$quantity" },
            totalValue: { $sum: { $multiply: ["$quantity", "$price"] } },
            avgPrice: { $avg: "$price" }
        }
    },
    { $sort: { totalValue: -1 } }
]);
```

### Monthly Sales Report

**MySQL:**
```sql
SELECT 
    DATE_FORMAT(created_at, '%Y-%m') AS month,
    COUNT(*) AS order_count,
    SUM(total_amount) AS total_sales
FROM orders
GROUP BY DATE_FORMAT(created_at, '%Y-%m')
ORDER BY month DESC;
```

**MongoDB:**
```javascript
db.orders.aggregate([
    {
        $group: {
            _id: {
                year: { $year: "$createdAt" },
                month: { $month: "$createdAt" }
            },
            orderCount: { $sum: 1 },
            totalSales: { $sum: "$totalAmount" }
        }
    },
    {
        $project: {
            _id: 0,
            month: {
                $concat: [
                    { $toString: "$_id.year" },
                    "-",
                    { $toString: { $cond: [{ $lt: ["$_id.month", 10] }, { $concat: ["0", { $toString: "$_id.month" }] }, { $toString: "$_id.month" }] } }
                ]
            },
            orderCount: 1,
            totalSales: 1
        }
    },
    { $sort: { month: -1 } }
]);
```

---

## Data Maintenance

### Delete All Orders (Use with Caution!)

**MySQL:**
```sql
DELETE FROM order_items;
DELETE FROM orders;
```

**MongoDB:**
```javascript
db.orders.deleteMany({});
```

### Delete All Inventory (Use with Caution!)

**MySQL:**
```sql
DELETE FROM inventory;
```

**MongoDB:**
```javascript
db.inventory.deleteMany({});
```

### Reset Inventory Quantities

**MySQL:**
```sql
UPDATE inventory SET quantity = 100 WHERE category = 'Electronics';
```

**MongoDB:**
```javascript
db.inventory.updateMany(
    { category: "Electronics" },
    { $set: { quantity: 100, updatedAt: new Date() } }
);
```

### Update Order Status

**MySQL:**
```sql
UPDATE orders SET status = 'SHIPPED', updated_at = NOW() WHERE order_number = 'ORD-001';
```

**MongoDB:**
```javascript
db.orders.updateOne(
    { orderNumber: "ORD-001" },
    { $set: { status: "SHIPPED", updatedAt: new Date() } }
);
```

### Add New Inventory Item

**MySQL:**
```sql
INSERT INTO inventory (product_id, product_name, description, quantity, price, category)
VALUES ('PROD-009', 'New Product', 'Product description', 50, 99.99, 'Electronics');
```

**MongoDB:**
```javascript
db.inventory.insertOne({
    productId: "PROD-009",
    productName: "New Product",
    description: "Product description",
    quantity: 50,
    price: 99.99,
    category: "Electronics",
    createdAt: new Date(),
    updatedAt: new Date()
});
```

### Backup Data (Export)

**MySQL:**
```bash
mysqldump -u root -p order_db > order_db_backup.sql
```

**MongoDB:**
```bash
mongodump --uri="mongodb+srv://user:password@cluster.mongodb.net/order_db" --out=./backup
```

---

## Performance Tips

### MySQL Indexes
Ensure these indexes exist for optimal performance:
```sql
-- Already created in setup script
SHOW INDEXES FROM orders;
SHOW INDEXES FROM inventory;
```

### MongoDB Indexes
Ensure these indexes exist for optimal performance:
```javascript
// Already created in setup script
db.orders.getIndexes();
db.inventory.getIndexes();
```

### Query Optimization

**MySQL:**
- Use `EXPLAIN` to analyze query performance:
```sql
EXPLAIN SELECT * FROM orders WHERE customer_id = 'CUST-001';
```

**MongoDB:**
- Use `explain()` to analyze query performance:
```javascript
db.orders.find({ customerId: "CUST-001" }).explain("executionStats");
```

---

## Notes

- All timestamps in MongoDB are stored as `Date` objects
- MySQL uses `TIMESTAMP` with automatic updates
- Product IDs and Order Numbers are consistent across both databases
- Use transactions for multi-step operations in MySQL
- MongoDB operations are atomic at the document level
