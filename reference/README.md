# Reference Documentation

This folder contains all reference documentation, sample data files, and guides for the Dual DB Order Service.

## 📁 Folder Structure

```
reference/
├── database/                    # Database setup files and sample data
│   ├── README_DATABASE_SETUP.md    # Database setup instructions
│   ├── QUERY_REFERENCE.md          # Query examples for MySQL and MongoDB
│   ├── mysql_setup.sql             # MySQL database schema and sample data
│   ├── mongodb_setup.js            # MongoDB setup script
│   ├── mongodb_data.json           # MongoDB sample data (all collections)
│   ├── orders.json                 # Orders collection data
│   ├── orders_separate.json        # Orders without embedded items
│   ├── order_items.json            # Order items collection data
│   └── inventory.json              # Inventory collection data
├── postman/                     # Postman collection
│   └── Dual_DB_Order_Service.postman_collection.json
├── ENV_SETUP.md                 # Environment variables setup guide
├── ENV_TROUBLESHOOTING.md       # Environment variables troubleshooting
├── DATABASE_SWITCHING_GUIDE.md  # How to switch between databases
├── TESTING_GUIDE.md             # Unit testing guide
├── TEST_REPORT_GUIDE.md         # Test report viewing guide
├── PROFILING_GUIDE.md           # Java profiling and performance analysis guide
├── PROFILING_QUICK_REFERENCE.md # Quick reference for profiling commands
├── PERFORMANCE_ENGINEERING_GUIDE.md # Performance engineering guide for Actuator endpoints
├── ACTUATOR_VIEWING_GUIDE.md   # How to view Spring Boot Actuator results
└── SONARQUBE_ISSUES.md         # SonarQube code quality issues and fixes
├── ELASTIC_CLOUD_INTEGRATION.md # Elastic Cloud metrics integration guide
└── ELASTIC_CLOUD_TEMPLATE_SETUP.md # Manual index template creation guide
```

## 📚 Documentation Index

### Database Documentation

- **[Database Setup Guide](database/README_DATABASE_SETUP.md)**
  - MySQL setup instructions
  - MongoDB setup instructions
  - Sample data import
  - Database verification

- **[Query Reference](database/QUERY_REFERENCE.md)**
  - Common MySQL queries
  - Common MongoDB queries
  - Query equivalents
  - Analytics queries

### Configuration Documentation

- **[Environment Setup Guide](ENV_SETUP.md)**
  - Environment variable configuration
  - `.env` file setup
  - System environment variables
  - Priority order

- **[Environment Troubleshooting](ENV_TROUBLESHOOTING.md)**
  - Common issues and solutions
  - Verification steps
  - Debugging tips

- **[Database Switching Guide](DATABASE_SWITCHING_GUIDE.md)**
  - How to switch databases
  - Configuration changes
  - Verification checklist

### Testing Documentation

- **[Testing Guide](TESTING_GUIDE.md)**
  - Running tests
  - Test structure
  - Mocking with Mockito
  - Best practices

- **[Test Report Guide](TEST_REPORT_GUIDE.md)**
  - Viewing test reports
  - HTML report generation
  - Report locations
  - CI/CD integration

- **[Profiling Guide](PROFILING_GUIDE.md)**
  - Java profiling overview
  - Spring Boot Actuator monitoring
  - Java Flight Recorder (JFR)
  - VisualVM and JProfiler
  - Performance testing
  - Best practices

- **[Profiling Quick Reference](PROFILING_QUICK_REFERENCE.md)**
  - Quick command reference
  - Common profiling commands
  - Performance testing scripts
  - Key metrics to monitor

- **[Performance Engineering Guide](PERFORMANCE_ENGINEERING_GUIDE.md)**
  - Performance monitoring strategy
  - Actuator endpoints for performance analysis
  - Bottleneck identification
  - Troubleshooting workflows
  - Alerting and SLOs
  - Best practices for performance engineers

- **[Actuator Viewing Guide](ACTUATOR_VIEWING_GUIDE.md)**
  - How to view Actuator endpoints
  - Browser access methods
  - Command line examples
  - JSON formatting tips

- **[Elastic Cloud Integration](ELASTIC_CLOUD_INTEGRATION.md)**
  - Elastic Cloud setup
  - Metrics export configuration
  - Kibana dashboard creation
  - Troubleshooting guide

- **[Elastic Cloud Template Setup](ELASTIC_CLOUD_TEMPLATE_SETUP.md)**
  - Manual index template creation
  - Fixing template creation errors
  - Step-by-step Kibana Dev Tools instructions

## 📦 Sample Data Files

### MySQL Sample Data

**File:** `database/mysql_setup.sql`

Contains:
- Database creation
- Table schemas (orders, order_items, inventory)
- Indexes
- Sample data (consistent with MongoDB)

**Usage:**
```bash
# From project root
mysql -u root -p < reference/database/mysql_setup.sql
```

### MongoDB Sample Data

**Files:**
- `database/mongodb_setup.js` - JavaScript setup script
- `database/mongodb_data.json` - Complete data for all collections
- `database/orders.json` - Orders collection
- `database/order_items.json` - Order items collection
- `database/inventory.json` - Inventory collection

**Usage:**
```bash
# Using mongosh
mongosh "your-connection-string"
load('reference/database/mongodb_setup.js')

# Or import JSON files (from project root)
mongoimport --uri "your-connection-string" --collection orders --file reference/database/orders.json
```

## 🔧 Postman Collection

**File:** `postman/Dual_DB_Order_Service.postman_collection.json`

**Features:**
- All API endpoints pre-configured
- Environment variables support
- Request examples
- Response validation

**Import Steps:**
1. Open Postman
2. Click **Import**
3. Select `reference/postman/Dual_DB_Order_Service.postman_collection.json`
4. Set `baseUrl` variable to `http://localhost:8085`

## 🚀 Quick Links

- [Main README](../README.md) - Project overview and quick start
- [Database Setup](database/README_DATABASE_SETUP.md) - Database configuration
- [Environment Setup](ENV_SETUP.md) - Environment variables
- [Testing Guide](TESTING_GUIDE.md) - Unit testing
- [Swagger UI](http://localhost:8085/swagger-ui.html) - API documentation (when app is running)

## 📝 Notes

- All sample data files are consistent between MySQL and MongoDB
- Database scripts include verification queries
- Postman collection uses environment variables for easy switching
- All guides include troubleshooting sections
