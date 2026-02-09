// =====================================================
// MongoDB Database Setup Script for Dual DB Order Service
// Database: order_db
// Collections: orders, order_items, inventory
// 
// Note: This script matches MySQL structure with separate order_items collection
// Alternative: Use JSON files for import
// - inventory.json - Inventory collection data
// - orders.json - Orders collection data (with embedded items - for application use)
// - order_items.json - Order items collection data (separate - matches MySQL)
// - mongodb_data.json - Complete data with indexes
// See mongodb_import_from_json.md for import instructions
// =====================================================

// Step 1: Switch to order_db database (creates if not exists)
// =====================================================
use order_db;

// Optional: Drop collections if they exist (uncomment if you want to start fresh)
// db.order_items.drop();
// db.orders.drop();
// db.inventory.drop();

// Step 2: Create Collections and Insert Sample Data
// =====================================================

// Inventory Collection - Insert Sample Data
// =====================================================
db.inventory.insertMany([
    {
        productId: "PROD-001",
        productName: "Laptop Computer",
        description: "High-performance laptop with 16GB RAM, 512GB SSD, Intel i7 processor",
        quantity: 50,
        price: 999.99,
        category: "Electronics",
        createdAt: new Date("2024-01-15T10:00:00Z"),
        updatedAt: new Date("2024-01-15T10:00:00Z")
    },
    {
        productId: "PROD-002",
        productName: "Wireless Mouse",
        description: "Ergonomic wireless mouse with 2.4GHz connectivity",
        quantity: 100,
        price: 29.99,
        category: "Electronics",
        createdAt: new Date("2024-01-15T10:00:00Z"),
        updatedAt: new Date("2024-01-15T10:00:00Z")
    },
    {
        productId: "PROD-003",
        productName: "Mechanical Keyboard",
        description: "RGB mechanical keyboard with Cherry MX switches",
        quantity: 75,
        price: 149.99,
        category: "Electronics",
        createdAt: new Date("2024-01-15T10:00:00Z"),
        updatedAt: new Date("2024-01-15T10:00:00Z")
    },
    {
        productId: "PROD-004",
        productName: "Monitor 27 inch",
        description: "4K UHD monitor with HDR support, 144Hz refresh rate",
        quantity: 30,
        price: 399.99,
        category: "Electronics",
        createdAt: new Date("2024-01-15T10:00:00Z"),
        updatedAt: new Date("2024-01-15T10:00:00Z")
    },
    {
        productId: "PROD-005",
        productName: "USB-C Cable",
        description: "High-speed USB-C cable, 6ft length, supports fast charging",
        quantity: 200,
        price: 19.99,
        category: "Accessories",
        createdAt: new Date("2024-01-15T10:00:00Z"),
        updatedAt: new Date("2024-01-15T10:00:00Z")
    },
    {
        productId: "PROD-006",
        productName: "Webcam HD",
        description: "1080p HD webcam with built-in microphone",
        quantity: 60,
        price: 79.99,
        category: "Electronics",
        createdAt: new Date("2024-01-15T10:00:00Z"),
        updatedAt: new Date("2024-01-15T10:00:00Z")
    },
    {
        productId: "PROD-007",
        productName: "Desk Lamp",
        description: "LED desk lamp with adjustable brightness and color temperature",
        quantity: 45,
        price: 49.99,
        category: "Accessories",
        createdAt: new Date("2024-01-15T10:00:00Z"),
        updatedAt: new Date("2024-01-15T10:00:00Z")
    },
    {
        productId: "PROD-008",
        productName: "Laptop Stand",
        description: "Aluminum laptop stand with adjustable height and ventilation",
        quantity: 35,
        price: 39.99,
        category: "Accessories",
        createdAt: new Date("2024-01-15T10:00:00Z"),
        updatedAt: new Date("2024-01-15T10:00:00Z")
    }
]);

// Orders Collection - Insert Sample Data (without embedded items to match MySQL structure)
// =====================================================
db.orders.insertMany([
    {
        orderNumber: "ORD-001",
        customerId: "CUST-001",
        customerName: "John Doe",
        customerEmail: "john.doe@example.com",
        totalAmount: 1029.98,
        status: "CONFIRMED",
        createdAt: new Date("2024-01-20T09:30:00Z"),
        updatedAt: new Date("2024-01-20T09:30:00Z")
    },
    {
        orderNumber: "ORD-002",
        customerId: "CUST-002",
        customerName: "Jane Smith",
        customerEmail: "jane.smith@example.com",
        totalAmount: 179.98,
        status: "PENDING",
        createdAt: new Date("2024-01-21T14:15:00Z"),
        updatedAt: new Date("2024-01-21T14:15:00Z")
    },
    {
        orderNumber: "ORD-003",
        customerId: "CUST-003",
        customerName: "Robert Johnson",
        customerEmail: "robert.johnson@example.com",
        totalAmount: 449.98,
        status: "SHIPPED",
        createdAt: new Date("2024-01-22T11:45:00Z"),
        updatedAt: new Date("2024-01-22T11:45:00Z")
    },
    {
        orderNumber: "ORD-004",
        customerId: "CUST-001",
        customerName: "John Doe",
        customerEmail: "john.doe@example.com",
        totalAmount: 89.98,
        status: "DELIVERED",
        createdAt: new Date("2024-01-23T16:20:00Z"),
        updatedAt: new Date("2024-01-23T16:20:00Z")
    }
]);

// Order Items Collection - Insert Sample Data (separate collection matching MySQL structure)
// =====================================================
// Note: In MongoDB, we use orderNumber as reference instead of order_id
// Order ORD-001: Laptop + Mouse
db.order_items.insertMany([
    {
        orderNumber: "ORD-001",
        productId: "PROD-001",
        productName: "Laptop Computer",
        quantity: 1,
        price: 999.99,
        subtotal: 999.99
    },
    {
        orderNumber: "ORD-001",
        productId: "PROD-002",
        productName: "Wireless Mouse",
        quantity: 1,
        price: 29.99,
        subtotal: 29.99
    }
]);

// Order ORD-002: Keyboard + Mouse
db.order_items.insertMany([
    {
        orderNumber: "ORD-002",
        productId: "PROD-003",
        productName: "Mechanical Keyboard",
        quantity: 1,
        price: 149.99,
        subtotal: 149.99
    },
    {
        orderNumber: "ORD-002",
        productId: "PROD-002",
        productName: "Wireless Mouse",
        quantity: 1,
        price: 29.99,
        subtotal: 29.99
    }
]);

// Order ORD-003: Monitor + Cable + Stand
db.order_items.insertMany([
    {
        orderNumber: "ORD-003",
        productId: "PROD-004",
        productName: "Monitor 27 inch",
        quantity: 1,
        price: 399.99,
        subtotal: 399.99
    },
    {
        orderNumber: "ORD-003",
        productId: "PROD-005",
        productName: "USB-C Cable",
        quantity: 1,
        price: 19.99,
        subtotal: 19.99
    },
    {
        orderNumber: "ORD-003",
        productId: "PROD-008",
        productName: "Laptop Stand",
        quantity: 1,
        price: 39.99,
        subtotal: 39.99
    }
]);

// Order ORD-004: Webcam + Lamp
db.order_items.insertMany([
    {
        orderNumber: "ORD-004",
        productId: "PROD-006",
        productName: "Webcam HD",
        quantity: 1,
        price: 79.99,
        subtotal: 79.99
    },
    {
        orderNumber: "ORD-004",
        productId: "PROD-007",
        productName: "Desk Lamp",
        quantity: 1,
        price: 49.99,
        subtotal: 49.99
    }
]);

// Step 3: Create Indexes for Better Query Performance
// =====================================================

// Orders Collection Indexes
db.orders.createIndex({ orderNumber: 1 }, { unique: true, name: "idx_order_number" });
db.orders.createIndex({ customerId: 1 }, { name: "idx_customer_id" });
db.orders.createIndex({ status: 1 }, { name: "idx_status" });
db.orders.createIndex({ createdAt: -1 }, { name: "idx_created_at" });

// Order Items Collection Indexes
db.order_items.createIndex({ orderNumber: 1 }, { name: "idx_order_number" });
db.order_items.createIndex({ productId: 1 }, { name: "idx_product_id" });

// Inventory Collection Indexes
db.inventory.createIndex({ productId: 1 }, { unique: true, name: "idx_product_id" });
db.inventory.createIndex({ category: 1 }, { name: "idx_category" });
db.inventory.createIndex({ quantity: 1 }, { name: "idx_quantity" });

// Step 4: Verify Data
// =====================================================
print("\n=============================================");
print("Database Setup Verification");
print("=============================================\n");

print("Inventory Collection:");
print("Total documents: " + db.inventory.countDocuments());
print("\nSample inventory documents:");
db.inventory.find().limit(3).forEach(function(doc) {
    print("  - " + doc.productId + ": " + doc.productName + " (Qty: " + doc.quantity + ", Price: $" + doc.price + ")");
});

print("\nOrders Collection:");
print("Total documents: " + db.orders.countDocuments());
print("\nSample orders:");
db.orders.find().limit(3).forEach(function(doc) {
    print("  - " + doc.orderNumber + ": " + doc.customerName + " (Total: $" + doc.totalAmount + ", Status: " + doc.status + ")");
});

print("\nOrder Items Collection:");
print("Total documents: " + db.order_items.countDocuments());
print("\nSample order items:");
db.order_items.find().limit(5).forEach(function(doc) {
    print("  - Order: " + doc.orderNumber + ", Product: " + doc.productName + " (Qty: " + doc.quantity + ", Subtotal: $" + doc.subtotal + ")");
});

print("\n=============================================");
print("Indexes Created:");
print("=============================================\n");
print("Orders indexes:");
db.orders.getIndexes().forEach(function(index) {
    print("  - " + index.name + ": " + JSON.stringify(index.key));
});
print("\nOrder Items indexes:");
db.order_items.getIndexes().forEach(function(index) {
    print("  - " + index.name + ": " + JSON.stringify(index.key));
});
print("\nInventory indexes:");
db.inventory.getIndexes().forEach(function(index) {
    print("  - " + index.name + ": " + JSON.stringify(index.key));
});

// Step 5: Sample Queries for Testing
// =====================================================
print("\n=============================================");
print("Sample Queries (commented - uncomment to run)");
print("=============================================\n");

// Query 1: Get all orders with their items (using aggregation)
// db.orders.aggregate([
//     {
//         $lookup: {
//             from: "order_items",
//             localField: "orderNumber",
//             foreignField: "orderNumber",
//             as: "items"
//         }
//     }
// ]).pretty();

// Query 2: Get inventory by category
// db.inventory.find({ category: "Electronics" }).pretty();

// Query 3: Get low stock items (quantity < 50)
// db.inventory.find({ quantity: { $lt: 50 } }).sort({ quantity: 1 }).pretty();

// Query 4: Get orders by status
// db.orders.find({ status: "PENDING" }).pretty();

// Query 5: Get customer order history with items
// db.orders.aggregate([
//     { $match: { customerId: "CUST-001" } },
//     {
//         $lookup: {
//             from: "order_items",
//             localField: "orderNumber",
//             foreignField: "orderNumber",
//             as: "items"
//         }
//     },
//     { $sort: { createdAt: -1 } }
// ]).pretty();

// Query 6: Get orders with specific product
// db.order_items.find({ productId: "PROD-002" }).pretty();

// Query 7: Aggregate - Total sales by status
// db.orders.aggregate([
//     { $group: { _id: "$status", totalAmount: { $sum: "$totalAmount" }, count: { $sum: 1 } } },
//     { $sort: { totalAmount: -1 } }
// ]);

// Query 8: Aggregate - Inventory by category
// db.inventory.aggregate([
//     { $group: { _id: "$category", totalQuantity: { $sum: "$quantity" }, avgPrice: { $avg: "$price" } } },
//     { $sort: { totalQuantity: -1 } }
// ]);

print("\n=============================================");
print("Script completed successfully!");
print("=============================================\n");
