# Project Summary

This document provides a quick overview of the Dual DB Order Service project structure and key files.

## 📁 Project Organization

```
dualdborderservice/
├── README.md                      # Main comprehensive documentation (START HERE!)
├── .env.example                   # Environment variables template
├── pom.xml                        # Maven configuration
│
├── src/                           # Source code
│   ├── main/                      # Application code
│   └── test/                      # Unit tests (33 tests)
│
├── reference/                     # 📚 ALL REFERENCE DOCUMENTATION
│   ├── README.md                  # Reference documentation index
│   ├── QUICK_START.md             # 5-minute quick start guide
│   │
│   ├── database/                  # Database files and guides
│   │   ├── README_DATABASE_SETUP.md    # Database setup instructions
│   │   ├── QUERY_REFERENCE.md          # Query examples
│   │   ├── mysql_setup.sql             # MySQL schema and data
│   │   ├── mongodb_setup.js            # MongoDB setup script
│   │   ├── mongodb_data.json           # Complete MongoDB data
│   │   ├── orders.json                 # Orders collection
│   │   ├── order_items.json            # Order items collection
│   │   └── inventory.json              # Inventory collection
│   │
│   ├── postman/                   # Postman collection
│   │   └── Dual_DB_Order_Service.postman_collection.json
│   │
│   ├── ENV_SETUP.md               # Environment variables guide
│   ├── ENV_TROUBLESHOOTING.md     # Environment troubleshooting
│   ├── DATABASE_SWITCHING_GUIDE.md # Database switching guide
│   ├── TESTING_GUIDE.md           # Unit testing guide
│   └── TEST_REPORT_GUIDE.md       # Test report viewing guide
│
```

## 🎯 Key Files to Know

### Getting Started
1. **README.md** - Start here! Comprehensive guide with all details
2. **reference/QUICK_START.md** - 5-minute quick start
3. **.env.example** - Copy to `.env` and configure

### Configuration
- **src/main/resources/application.yml** - Application configuration
- **src/main/java/.../config/** - Configuration classes
  - `DatabaseConfig.java` - Conditional database configuration
  - `ConditionalRepositoryConfig.java` - Repository scanning
  - `EnvironmentInitializer.java` - .env file loading

### Database Setup
- **reference/database/mysql_setup.sql** - MySQL setup
- **reference/database/mongodb_setup.js** - MongoDB setup
- **reference/database/README_DATABASE_SETUP.md** - Setup instructions

### Testing
- **src/test/** - All unit tests
- **reference/TESTING_GUIDE.md** - Testing instructions
- **reference/TEST_REPORT_GUIDE.md** - Viewing test reports

### API Testing
- **reference/postman/Dual_DB_Order_Service.postman_collection.json** - Postman collection
- **Swagger UI**: `http://localhost:8085/swagger-ui.html` (when app is running)

## 🚀 Quick Commands

```bash
# Build
mvn clean install

# Run
mvn spring-boot:run

# Test
mvn test

# Generate test report
mvn surefire-report:report
start target\site\surefire-report.html
```

## 📚 Documentation Navigation

| Need | Go To |
|------|-------|
| **Getting Started** | [README.md](README.md) |
| **Quick Start** | [reference/QUICK_START.md](reference/QUICK_START.md) |
| **Database Setup** | [reference/database/README_DATABASE_SETUP.md](reference/database/README_DATABASE_SETUP.md) |
| **Environment Config** | [reference/ENV_SETUP.md](reference/ENV_SETUP.md) |
| **Testing** | [reference/TESTING_GUIDE.md](reference/TESTING_GUIDE.md) |
| **Test Reports** | [reference/TEST_REPORT_GUIDE.md](reference/TEST_REPORT_GUIDE.md) |
| **Database Switching** | [reference/DATABASE_SWITCHING_GUIDE.md](reference/DATABASE_SWITCHING_GUIDE.md) |
| **Query Examples** | [reference/database/QUERY_REFERENCE.md](reference/database/QUERY_REFERENCE.md) |

## 🔍 Finding Information

### How to Start the Microservice?
→ See [README.md - Quick Start](README.md#-quick-start)

### How Dual DB Works?
→ See [README.md - Architecture Overview](README.md#-architecture-overview)

### How to View Swagger?
→ See [README.md - API Documentation](README.md#-api-documentation)

### How to Use Postman?
→ See [README.md - Postman Collection](README.md#postman-collection)

### Sample Data Files?
→ See [reference/database/](reference/database/)

### How Conditional Config Works?
→ See [README.md - Configuration Details](README.md#-configuration-details)

### How Environment Config Loads?
→ See [README.md - Configuration Details](README.md#how-environment-config-loads-dynamically)

### How to Run Tests?
→ See [reference/TESTING_GUIDE.md](reference/TESTING_GUIDE.md)

### How to View Test Reports?
→ See [reference/TEST_REPORT_GUIDE.md](reference/TEST_REPORT_GUIDE.md)

## ✅ Checklist for New Developers

- [ ] Read [README.md](README.md)
- [ ] Copy `.env.example` to `.env` and configure
- [ ] Setup database (MySQL or MongoDB)
- [ ] Run `mvn clean install`
- [ ] Run `mvn spring-boot:run`
- [ ] Access Swagger UI: `http://localhost:8085/swagger-ui.html`
- [ ] Import Postman collection from `reference/postman/`
- [ ] Run tests: `mvn test`
- [ ] Review test reports: `mvn surefire-report:report`

## 📝 Notes

- All reference documentation is in the `reference/` folder
- Sample data files are in `reference/database/`
- Postman collection is in `reference/postman/`
- The main README.md is the entry point for all documentation
