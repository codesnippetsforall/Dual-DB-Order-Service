# MongoDB Import from JSON Files

This guide explains how to import MongoDB data from the JSON files provided.

## JSON Files Available

1. **mongodb_data.json** - Complete data file with all collections and indexes
2. **inventory.json** - Inventory collection data only
3. **orders.json** - Orders collection data only

## Import Methods

### Method 1: Using MongoDB Compass (GUI)

1. Open MongoDB Compass
2. Connect to your MongoDB instance (Atlas or local)
3. Select database: `order_db`
4. For each collection:
   - Click on the collection name (or create it)
   - Click "ADD DATA" → "Import File"
   - Select the JSON file (`inventory.json` or `orders.json`)
   - Click "Import"

### Method 2: Using mongoimport Command Line Tool

#### Import Inventory Collection

```bash
mongoimport --uri="mongodb+srv://YOUR_MONGODB_USERNAME:YOUR_MONGODB_PASSWORD@YOUR_CLUSTER.mongodb.net/order_db?appName=Cluster0" \
  --collection=inventory \
  --file=reference/database/inventory.json \
  --jsonArray
```

#### Import Orders Collection

```bash
mongoimport --uri="mongodb+srv://YOUR_MONGODB_USERNAME:YOUR_MONGODB_PASSWORD@YOUR_CLUSTER.mongodb.net/order_db?appName=Cluster0" \
  --collection=orders \
  --file=reference/database/orders.json \
  --jsonArray
```

#### For Local MongoDB

```bash
# Inventory
mongoimport --db=order_db --collection=inventory --file=reference/database/inventory.json --jsonArray

# Orders
mongoimport --db=order_db --collection=orders --file=reference/database/orders.json --jsonArray
```

### Method 3: Using MongoDB Shell (mongosh) with JavaScript

Create a script to import from JSON:

```javascript
// import_from_json.js
use order_db;

// Read and parse JSON files
const inventoryData = JSON.parse(cat('reference/database/inventory.json'));
const ordersData = JSON.parse(cat('reference/database/orders.json'));

// Convert date strings to Date objects
inventoryData.forEach(item => {
    item.createdAt = new Date(item.createdAt);
    item.updatedAt = new Date(item.updatedAt);
});

ordersData.forEach(order => {
    order.createdAt = new Date(order.createdAt);
    order.updatedAt = new Date(order.updatedAt);
});

// Insert data
db.inventory.insertMany(inventoryData);
db.orders.insertMany(ordersData);

print("Data imported successfully!");
```

Run the script:
```bash
mongosh "mongodb+srv://..." < import_from_json.js
```

### Method 4: Using Node.js Script

Create `import_data.js`:

```javascript
const { MongoClient } = require('mongodb');
const fs = require('fs');

const uri = "mongodb+srv://YOUR_MONGODB_USERNAME:YOUR_MONGODB_PASSWORD@YOUR_CLUSTER.mongodb.net/order_db?appName=Cluster0";
const client = new MongoClient(uri);

async function importData() {
    try {
        await client.connect();
        const db = client.db('order_db');
        
        // Read JSON files
        const inventoryData = JSON.parse(fs.readFileSync('reference/database/inventory.json', 'utf8'));
        const ordersData = JSON.parse(fs.readFileSync('reference/database/orders.json', 'utf8'));
        
        // Convert date strings to Date objects
        inventoryData.forEach(item => {
            item.createdAt = new Date(item.createdAt);
            item.updatedAt = new Date(item.updatedAt);
        });
        
        ordersData.forEach(order => {
            order.createdAt = new Date(order.createdAt);
            order.updatedAt = new Date(order.updatedAt);
        });
        
        // Insert data
        await db.collection('inventory').insertMany(inventoryData);
        await db.collection('orders').insertMany(ordersData);
        
        console.log('Data imported successfully!');
    } catch (error) {
        console.error('Error importing data:', error);
    } finally {
        await client.close();
    }
}

importData();
```

Run:
```bash
node import_data.js
```

## Creating Indexes

After importing data, create indexes using MongoDB shell:

```javascript
use order_db;

// Orders Collection Indexes
db.orders.createIndex({ orderNumber: 1 }, { unique: true, name: "idx_order_number" });
db.orders.createIndex({ customerId: 1 }, { name: "idx_customer_id" });
db.orders.createIndex({ status: 1 }, { name: "idx_status" });
db.orders.createIndex({ createdAt: -1 }, { name: "idx_created_at" });
db.orders.createIndex({ "items.productId": 1 }, { name: "idx_items_product_id" });

// Inventory Collection Indexes
db.inventory.createIndex({ productId: 1 }, { unique: true, name: "idx_product_id" });
db.inventory.createIndex({ category: 1 }, { name: "idx_category" });
db.inventory.createIndex({ quantity: 1 }, { name: "idx_quantity" });
```

Or use the original `mongodb_setup.js` script which includes index creation.

## Date Handling

**Important**: The JSON files contain dates as ISO 8601 strings (e.g., `"2024-01-15T10:00:00Z"`).

When importing:
- **mongoimport**: Automatically converts ISO date strings to Date objects
- **MongoDB Compass**: Automatically converts ISO date strings to Date objects
- **Manual scripts**: You need to convert date strings to Date objects (see examples above)

## Verification

After importing, verify the data:

```javascript
use order_db;

// Check counts
print("Inventory count: " + db.inventory.countDocuments());
print("Orders count: " + db.orders.countDocuments());

// View sample data
db.inventory.find().limit(3).pretty();
db.orders.find().limit(2).pretty();
```

## Troubleshooting

### Error: Duplicate Key
If you get duplicate key errors, drop the collections first:
```javascript
db.inventory.drop();
db.orders.drop();
```

### Error: Invalid Date Format
Ensure dates are in ISO 8601 format: `YYYY-MM-DDTHH:mm:ssZ`

### Error: Connection Failed
- Check your MongoDB connection string
- Verify network access (for Atlas, check IP whitelist)
- Ensure credentials are correct

## Notes

- JSON files use ISO 8601 date format for compatibility
- Arrays are in JSON array format (`[...]`) for easy import
- All product IDs and order numbers match MySQL data for consistency
- Indexes should be created after data import for better performance
