// MongoDB Database Initialization Script
// Database: order_db
// Collections: orders, inventory

// Switch to order_db database
use order_db;

// Create orders collection with sample data
db.orders.insertMany([
    {
        orderNumber: "ORD-001",
        customerId: "CUST-001",
        customerName: "John Doe",
        customerEmail: "john.doe@example.com",
        totalAmount: 1029.98,
        status: "CONFIRMED",
        items: [
            {
                productId: "PROD-001",
                productName: "Laptop Computer",
                quantity: 1,
                price: 999.99,
                subtotal: 999.99
            },
            {
                productId: "PROD-002",
                productName: "Wireless Mouse",
                quantity: 1,
                price: 29.99,
                subtotal: 29.99
            }
        ],
        createdAt: new Date(),
        updatedAt: new Date()
    },
    {
        orderNumber: "ORD-002",
        customerId: "CUST-002",
        customerName: "Jane Smith",
        customerEmail: "jane.smith@example.com",
        totalAmount: 179.98,
        status: "PENDING",
        items: [
            {
                productId: "PROD-003",
                productName: "Mechanical Keyboard",
                quantity: 1,
                price: 149.99,
                subtotal: 149.99
            },
            {
                productId: "PROD-002",
                productName: "Wireless Mouse",
                quantity: 1,
                price: 29.99,
                subtotal: 29.99
            }
        ],
        createdAt: new Date(),
        updatedAt: new Date()
    }
]);

// Create inventory collection with sample data
db.inventory.insertMany([
    {
        productId: "PROD-001",
        productName: "Laptop Computer",
        description: "High-performance laptop with 16GB RAM",
        quantity: 50,
        price: 999.99,
        category: "Electronics",
        createdAt: new Date(),
        updatedAt: new Date()
    },
    {
        productId: "PROD-002",
        productName: "Wireless Mouse",
        description: "Ergonomic wireless mouse",
        quantity: 100,
        price: 29.99,
        category: "Electronics",
        createdAt: new Date(),
        updatedAt: new Date()
    },
    {
        productId: "PROD-003",
        productName: "Mechanical Keyboard",
        description: "RGB mechanical keyboard",
        quantity: 75,
        price: 149.99,
        category: "Electronics",
        createdAt: new Date(),
        updatedAt: new Date()
    },
    {
        productId: "PROD-004",
        productName: "Monitor 27 inch",
        description: "4K UHD monitor",
        quantity: 30,
        price: 399.99,
        category: "Electronics",
        createdAt: new Date(),
        updatedAt: new Date()
    },
    {
        productId: "PROD-005",
        productName: "USB-C Cable",
        description: "High-speed USB-C cable",
        quantity: 200,
        price: 19.99,
        category: "Accessories",
        createdAt: new Date(),
        updatedAt: new Date()
    }
]);

// Create indexes for better query performance
db.orders.createIndex({ orderNumber: 1 }, { unique: true });
db.orders.createIndex({ customerId: 1 });
db.orders.createIndex({ status: 1 });

db.inventory.createIndex({ productId: 1 }, { unique: true });
db.inventory.createIndex({ category: 1 });

// Display collections
print("Collections created:");
print("Orders count: " + db.orders.countDocuments());
print("Inventory count: " + db.inventory.countDocuments());
