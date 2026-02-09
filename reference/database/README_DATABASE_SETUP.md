# Database Setup Guide

This guide provides step-by-step instructions for setting up both MySQL and MongoDB databases with consistent sample data for the Dual DB Order Service.

## Prerequisites

### MySQL
- MySQL 8.0 or higher installed
- MySQL client access
- Root user access (or user with CREATE DATABASE privileges)

### MongoDB
- MongoDB Atlas account OR local MongoDB installation
- MongoDB shell (mongosh) or MongoDB Compass

## MySQL Setup

### Option 1: Using MySQL Command Line

```bash
# Connect to MySQL
mysql -u root -p

# Run the setup script (from project root)
source reference/database/mysql_setup.sql

# Or from command line directly (from project root):
mysql -u root -p < reference/database/mysql_setup.sql
```

### Option 2: Using MySQL Workbench

1. Open MySQL Workbench
2. Connect to your MySQL server
3. File → Open SQL Script → Select `reference/database/mysql_setup.sql`
4. Execute the script (⚡ icon or Ctrl+Shift+Enter)

### What the Script Does

1. **Creates Database**: `order_db` with UTF8MB4 encoding
2. **Creates Tables**:
   - `orders` - Main orders table
   - `order_items` - Order line items (embedded items)
   - `inventory` - Product inventory table
3. **Creates Indexes**: For better query performance
4. **Inserts Sample Data**:
   - 8 inventory products
   - 4 orders with multiple items
5. **Verifies Data**: Shows counts and sample records

### Sample Data Included

**Inventory (8 products)**:
- PROD-001: Laptop Computer ($999.99, Qty: 50)
- PROD-002: Wireless Mouse ($29.99, Qty: 100)
- PROD-003: Mechanical Keyboard ($149.99, Qty: 75)
- PROD-004: Monitor 27 inch ($399.99, Qty: 30)
- PROD-005: USB-C Cable ($19.99, Qty: 200)
- PROD-006: Webcam HD ($79.99, Qty: 60)
- PROD-007: Desk Lamp ($49.99, Qty: 45)
- PROD-008: Laptop Stand ($39.99, Qty: 35)

**Orders (4 orders)**:
- ORD-001: John Doe - Laptop + Mouse ($1029.98, CONFIRMED)
- ORD-002: Jane Smith - Keyboard + Mouse ($179.98, PENDING)
- ORD-003: Robert Johnson - Monitor + Cable + Stand ($449.98, SHIPPED)
- ORD-004: John Doe - Webcam + Lamp ($89.98, DELIVERED)

## MongoDB Setup

### Option 1: Using MongoDB Atlas (Cloud) - JavaScript Script

1. **Connect to MongoDB Atlas**:
   ```bash
   mongosh "mongodb+srv://YOUR_MONGODB_USERNAME:YOUR_MONGODB_PASSWORD@YOUR_CLUSTER.mongodb.net/order_db?appName=Cluster0"
   ```

2. **Run the setup script**:
   ```javascript
   load('reference/database/mongodb_setup.js')
   ```

### Option 1b: Using JSON Files (Recommended for Import Tools)

**Available JSON Files:**
- `mongodb_data.json` - Complete data file with all collections and indexes
- `inventory.json` - Inventory collection data only
- `orders.json` - Orders collection data only

**Using mongoimport:**
```bash
# Import inventory
mongoimport --uri="mongodb+srv://YOUR_MONGODB_USERNAME:YOUR_MONGODB_PASSWORD@YOUR_CLUSTER.mongodb.net/order_db?appName=Cluster0" \
  --collection=inventory \
  --file=reference/database/inventory.json \
  --jsonArray

# Import orders
mongoimport --uri="mongodb+srv://YOUR_MONGODB_USERNAME:YOUR_MONGODB_PASSWORD@YOUR_CLUSTER.mongodb.net/order_db?appName=Cluster0" \
  --collection=orders \
  --file=reference/database/orders.json \
  --jsonArray
```

**Using MongoDB Compass:**
1. Open MongoDB Compass
2. Connect to your MongoDB instance
3. Select database: `order_db`
4. Click "ADD DATA" → "Import File"
5. Select `inventory.json` or `orders.json`
6. Click "Import"

See `mongodb_import_from_json.md` for detailed import instructions.

### Option 2: Using Local MongoDB

```bash
# Connect to local MongoDB
mongosh

# Switch to order_db
use order_db

# Copy and paste the contents of database/mongodb_setup.js
# Or load from file:
load('reference/database/mongodb_setup.js')
```

### Option 3: Using MongoDB Compass

1. Open MongoDB Compass
2. Connect to your MongoDB instance (Atlas or local)
3. Select database: `order_db`
4. Open MongoDB Shell (bottom panel)
5. Copy and paste the contents of `reference/database/mongodb_setup.js`
6. Execute the script

### What the Script Does

1. **Creates Database**: `order_db` (created automatically on first use)
2. **Creates Collections**:
   - `orders` - Orders collection with embedded items
   - `inventory` - Inventory collection
3. **Inserts Sample Data**: Same data as MySQL (8 products, 4 orders)
4. **Creates Indexes**: For better query performance
5. **Verifies Data**: Shows counts and sample documents

### Sample Data

The MongoDB script inserts the **exact same data** as MySQL:
- Same product IDs, names, prices, quantities
- Same order numbers, customer IDs, amounts
- Same order items and relationships

## Verification Queries

### MySQL Verification

```sql
-- Check inventory count
SELECT COUNT(*) AS inventory_count FROM inventory;

-- Check orders count
SELECT COUNT(*) AS orders_count FROM orders;

-- View all inventory
SELECT * FROM inventory;

-- View all orders with item count
SELECT o.*, COUNT(oi.product_id) AS item_count
FROM orders o
LEFT JOIN order_items oi ON o.id = oi.order_id
GROUP BY o.id;
```

### MongoDB Verification

```javascript
// Check inventory count
db.inventory.countDocuments();

// Check orders count
db.orders.countDocuments();

// View all inventory
db.inventory.find().pretty();

// View all orders
db.orders.find().pretty();

// View orders with item count
db.orders.aggregate([
    { $project: { 
        orderNumber: 1, 
        customerName: 1, 
        totalAmount: 1, 
        status: 1, 
        itemCount: { $size: "$items" } 
    }}
]);
```

## Data Consistency

Both MySQL and MongoDB scripts insert **identical sample data**:

✅ Same product IDs (PROD-001 through PROD-008)  
✅ Same order numbers (ORD-001 through ORD-004)  
✅ Same customer IDs (CUST-001, CUST-002, CUST-003)  
✅ Same prices and quantities  
✅ Same order relationships  

This ensures that switching between databases will show the same data.

## Troubleshooting

### MySQL Issues

**Error: Access denied**
- Ensure MySQL user has CREATE DATABASE privileges
- Check username/password

**Error: Table already exists**
- The script uses `CREATE TABLE IF NOT EXISTS`, so it's safe to run multiple times
- To start fresh, drop tables first:
  ```sql
  DROP TABLE IF EXISTS order_items;
  DROP TABLE IF EXISTS orders;
  DROP TABLE IF EXISTS inventory;
  ```

### MongoDB Issues

**Error: Cannot connect to Atlas**
- Check network access (IP whitelist in Atlas)
- Verify connection string credentials
- Ensure MongoDB driver is up to date

**Error: Collection already exists**
- The script will insert duplicate data if run multiple times
- To start fresh, uncomment the drop statements at the top of the script:
  ```javascript
  db.orders.drop();
  db.inventory.drop();
  ```

## Next Steps

After running the setup scripts:

1. **Update `.env` file**:
   ```env
   # For MySQL
   APP_DATABASE=mysql
   
   # For MongoDB
   APP_DATABASE=mongo
   ```

2. **Start the Spring Boot application**:
   ```bash
   mvn spring-boot:run
   ```

3. **Test the API**:
   - Swagger UI: http://localhost:8085/swagger-ui.html
   - Postman Collection: `reference/postman/Dual_DB_Order_Service.postman_collection.json`

4. **Verify data is accessible**:
   ```bash
   # Get all inventory
   curl http://localhost:8085/api/inventory
   
   # Get all orders
   curl http://localhost:8085/api/orders
   ```

## Additional Resources

- MySQL Documentation: https://dev.mysql.com/doc/
- MongoDB Documentation: https://docs.mongodb.com/
- Spring Data JPA: https://spring.io/projects/spring-data-jpa
- Spring Data MongoDB: https://spring.io/projects/spring-data-mongodb
