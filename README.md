# Dual DB Order Service

A comprehensive Spring Boot microservice that supports both MySQL and MongoDB databases with seamless switching via configuration properties. This project demonstrates enterprise-level architecture with dual database support, comprehensive testing, and production-ready features.

## 📋 Table of Contents

- [Features](#features)
- [Prerequisites](#prerequisites)
- [Quick Start](#quick-start)
- [Architecture Overview](#architecture-overview)
- [Database Configuration](#database-configuration)
- [Running the Application](#running-the-application)
- [API Documentation](#api-documentation)
- [Testing](#testing)
- [Performance Profiling and Monitoring](#performance-profiling-and-monitoring)
- [Project Structure](#project-structure)
- [Configuration Details](#configuration-details)
- [Troubleshooting](#troubleshooting)
- [Contributing](#contributing)

## ✨ Features

- **🔄 Dual Database Support**: Switch between MySQL and MongoDB without code changes
- **📦 Order Management**: Complete CRUD operations for orders with inventory integration
- **📊 Inventory Management**: Complete CRUD operations for inventory
- **🔗 Database Integration**: Orders automatically validate and update inventory quantities
- **🌐 RESTful API**: Well-structured REST endpoints following best practices
- **📚 Swagger Documentation**: Interactive API documentation with OpenAPI 3.0
- **✅ Unit Tests**: Comprehensive test coverage (33 tests) for controllers and services
- **📊 Code Coverage**: JaCoCo integration for code coverage reports
- **🔍 Performance Monitoring**: Spring Boot Actuator for metrics and profiling
- **🏗️ Clean Architecture**: Separation of concerns with proper layering
- **🔐 Environment Variables**: Secure credential management via `.env` file
- **📝 Postman Collection**: Ready-to-use API collection for testing

## 🚀 Prerequisites

- **Java**: 17 or higher
- **Maven**: 3.6+ 
- **MySQL**: 8.0+ (for MySQL mode)
- **MongoDB**: Atlas account or local MongoDB 4.4+ (for MongoDB mode)
- **IDE**: IntelliJ IDEA, Eclipse, or VS Code (optional)

## 🏃 Quick Start

### 1. Clone the Repository
```bash
git clone <repository-url>
cd dualdborderservice
```

### 2. Build the Project
```bash
mvn clean install
```

### 3. Configure Environment Variables

Copy the example `.env` file and update with your credentials:
```bash
cp .env.example .env
```

Edit `.env` file:
```env
APP_DATABASE=mysql
MYSQL_URL=jdbc:mysql://localhost:3306/YOUR_DATABASE_NAME
MYSQL_USERNAME=YOUR_MYSQL_USERNAME
MYSQL_PASSWORD=YOUR_MYSQL_PASSWORD
```

### 4. Setup Database

**For MySQL:**
```bash
# From project root directory
mysql -u root -p < reference/database/mysql_setup.sql
```

**For MongoDB:**
```bash
# Using MongoDB Compass or mongosh
# Import data from reference/database/mongodb_data.json
# See reference/database/README_DATABASE_SETUP.md for detailed instructions
```

See [Database Setup Guide](reference/database/README_DATABASE_SETUP.md) for detailed instructions.

### 5. Run the Application
```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8085`

### 6. Access Swagger UI
Open your browser and navigate to:
```
http://localhost:8085/swagger-ui.html
```

## 🏗️ Architecture Overview

### How Dual Database Works

The application uses **conditional configuration** to enable only the selected database at runtime:

1. **Configuration Layer** (`DatabaseConfig.java`):
   - Excludes both database auto-configurations globally
   - Conditionally imports MySQL or MongoDB configurations based on `app.database` property

2. **Repository Layer** (`ConditionalRepositoryConfig.java`):
   - Enables JPA repositories for MySQL when `app.database=mysql`
   - Enables MongoDB repositories when `app.database=mongo`

3. **Service Layer**:
   - Uses `@Autowired(required = false)` for optional repository injection
   - Routes database calls based on `databaseType` property
   - Handles ID conversion between MySQL (Long) and MongoDB (ObjectId String)

4. **ID Conversion** (`MongoIdConverter.java`):
   - Converts MongoDB ObjectId strings to Long for DTO compatibility
   - Uses hash-based conversion for consistent numeric representation

**Key Files:**
- `src/main/java/com/dualdb/orderservice/config/DatabaseConfig.java`
- `src/main/java/com/dualdb/orderservice/config/ConditionalRepositoryConfig.java`
- `src/main/java/com/dualdb/orderservice/util/MongoIdConverter.java`

See [Configuration Details](#configuration-details) for more information.

## ⚙️ Database Configuration

### Environment Variables

The application supports three methods for configuration:

#### Method 1: `.env` File (Recommended for Local Development)

1. Copy `.env.example` to `.env`
2. Update credentials in `.env` file
3. The file is automatically loaded at startup

**Advantages:**
- Easy to manage locally
- Not committed to Git (already in `.gitignore`)
- Works across different operating systems

#### Method 2: System Environment Variables (Recommended for Production)

**Windows PowerShell:**
```powershell
$env:APP_DATABASE="mysql"
$env:MYSQL_USERNAME="myuser"
$env:MYSQL_PASSWORD="mypassword"
```

**Linux/Mac:**
```bash
export APP_DATABASE=mysql
export MYSQL_USERNAME=myuser
export MYSQL_PASSWORD=mypassword
```

#### Method 3: Direct Configuration in `application.yml`

Edit `src/main/resources/application.yml` directly (less secure).

### Available Environment Variables

| Variable | Description | Default | Required |
|----------|-------------|---------|----------|
| `APP_DATABASE` | Database type: `mysql` or `mongo` | `mysql` | No |
| `SERVER_PORT` | Application server port | `8085` | No |
| `MYSQL_URL` | MySQL JDBC connection URL | `jdbc:mysql://localhost:3306/YOUR_DATABASE_NAME` | Yes (if MySQL) |
| `MYSQL_USERNAME` | MySQL username | `YOUR_MYSQL_USERNAME` | Yes (if MySQL) |
| `MYSQL_PASSWORD` | MySQL password | `YOUR_MYSQL_PASSWORD` | Yes (if MySQL) |
| `MYSQL_DDL_AUTO` | Hibernate DDL mode | `update` | No |
| `MYSQL_SHOW_SQL` | Show SQL queries in logs | `true` | No |
| `MYSQL_FORMAT_SQL` | Format SQL queries | `true` | No |
| `MONGODB_URI` | MongoDB connection URI | (see .env.example) | Yes (if MongoDB) |
| `MONGODB_DATABASE` | MongoDB database name | `order_db` | Yes (if MongoDB) |
| `SPRING_APP_NAME` | Spring application name | `dual-db-order-service` | No |

### How Environment Config Loads Dynamically

The application uses `EnvironmentInitializer` to load `.env` file **before** Spring Boot processes `application.yml`:

1. **`EnvironmentInitializer.java`**: Implements `ApplicationContextInitializer`
   - Loads `.env` file from project root
   - Converts entries to Spring PropertySource
   - Adds with highest priority (before application.yml)

2. **Priority Order** (highest to lowest):
   - System Environment Variables
   - `.env` file (via EnvironmentInitializer)
   - `application.yml` defaults

3. **`application.yml`** uses placeholders:
   ```yaml
   spring:
     datasource:
       username: ${MYSQL_USERNAME:YOUR_MYSQL_USERNAME}  # Uses env var or default
   ```

See [Environment Setup Guide](reference/ENV_SETUP.md) for detailed information.

## 🚀 Running the Application

### Start the Microservice

```bash
# From project root directory
mvn spring-boot:run
```

### Verify Application is Running

1. Check logs for:
   ```
   Started DualDbOrderServiceApplication in X.XXX seconds
   ```

2. Test health endpoint:
   ```bash
   curl http://localhost:8085/api/orders
   ```

3. Access Swagger UI:
   ```
   http://localhost:8085/swagger-ui.html
   ```

### Switch Between Databases

1. **Update `.env` file:**
   ```env
   APP_DATABASE=mongo  # Change from mysql to mongo
   ```

2. **Restart the application:**
   ```bash
   mvn spring-boot:run
   ```

No code changes required! See [Database Switching Guide](reference/DATABASE_SWITCHING_GUIDE.md) for details.

## 📚 API Documentation

### Swagger UI

Once the application is running, access interactive API documentation:

**URL:** `http://localhost:8085/swagger-ui.html`

**Features:**
- Interactive API testing
- Request/Response examples
- Schema definitions
- Try-it-out functionality

**API Docs JSON:** `http://localhost:8085/api-docs`

### Postman Collection

Import the Postman collection for API testing:

**Location:** `reference/postman/Dual_DB_Order_Service.postman_collection.json`

**Steps:**
1. Open Postman
2. Click **Import**
3. Select `reference/postman/Dual_DB_Order_Service.postman_collection.json`
4. Set `baseUrl` variable to `http://localhost:8085`

### API Endpoints

#### Order Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/orders` | Create a new order |
| GET | `/api/orders` | Get all orders |
| GET | `/api/orders/{id}` | Get order by ID |
| GET | `/api/orders/order-number/{orderNumber}` | Get order by order number |
| PUT | `/api/orders/{id}` | Update an order |
| PATCH | `/api/orders/{id}/status?status={status}` | Update order status |
| DELETE | `/api/orders/{id}` | Delete an order |

#### Inventory Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/inventory` | Create inventory item |
| GET | `/api/inventory` | Get all inventory items |
| GET | `/api/inventory/{id}` | Get inventory by ID |
| GET | `/api/inventory/product/{productId}` | Get inventory by product ID |
| PUT | `/api/inventory/{id}` | Update inventory item |
| PATCH | `/api/inventory/product/{productId}/quantity?quantity={qty}` | Update quantity |
| DELETE | `/api/inventory/{id}` | Delete inventory item |

### Sample Requests

**Create Order:**
```bash
curl -X POST http://localhost:8085/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "CUST-001",
    "customerName": "John Doe",
    "customerEmail": "john@example.com",
    "totalAmount": 150.0,
    "items": [
      {
        "productId": "PROD-001",
        "productName": "Laptop",
        "quantity": 1,
        "price": 1000.0,
        "subtotal": 1000.0
      }
    ]
  }'
```

**Get All Orders:**
```bash
curl http://localhost:8085/api/orders
```

## 🧪 Testing

### Run Unit Tests

```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=OrderControllerTest

# Run specific test method
mvn test -Dtest=OrderControllerTest#testCreateOrder
```

### Test Coverage

The project includes **33 comprehensive unit tests**:

- **Controller Tests** (18 tests):
  - `OrderControllerTest`: 9 tests
  - `InventoryControllerTest`: 9 tests

- **Service Tests** (15 tests):
  - `OrderServiceImplTest`: 6 tests
  - `InventoryServiceImplTest`: 9 tests

### View Test Reports

#### Text Reports
Location: `target/surefire-reports/*.txt`

```bash
# View all test reports (Windows PowerShell)
Get-Content target\surefire-reports\*.txt

# View specific report
Get-Content target\surefire-reports\com.dualdb.orderservice.controller.OrderControllerTest.txt
```

#### HTML Report
Generate and view HTML report:

```bash
# Generate HTML report
mvn surefire-report:report

# Open in browser (Windows)
start target\site\surefire-report.html
```

Location: `target/site/surefire-report.html`

#### Code Coverage Report (JaCoCo)
Generate code coverage report:

```bash
# Run tests and generate coverage report
mvn clean test jacoco:report

# Open coverage report in browser (Windows)
start target\site\jacoco\index.html
```

Location: `target/site/jacoco/index.html`

**Coverage Report Shows:**
- Line coverage percentage
- Branch coverage
- Method coverage
- Class coverage
- Package-level coverage

See [Testing Guide](reference/TESTING_GUIDE.md) and [Test Report Guide](reference/TEST_REPORT_GUIDE.md) for detailed information.

## 🔍 Performance Profiling and Monitoring

The application includes Spring Boot Actuator for built-in monitoring and profiling capabilities.

### Actuator Endpoints

After starting the application, access monitoring endpoints:

```bash
# Health check
curl http://localhost:8085/actuator/health

# List all metrics
curl http://localhost:8085/actuator/metrics

# Get specific metric (e.g., JVM memory)
curl http://localhost:8085/actuator/metrics/jvm.memory.used

# Thread dump
curl http://localhost:8085/actuator/threaddump

# Prometheus metrics
curl http://localhost:8085/actuator/prometheus
```

### Available Endpoints

| Endpoint | URL | Description |
|----------|-----|-------------|
| Health | `/actuator/health` | Application health status |
| Metrics | `/actuator/metrics` | List all available metrics |
| Prometheus | `/actuator/prometheus` | Prometheus-compatible metrics |
| Thread Dump | `/actuator/threaddump` | Current thread dump |
| Heap Dump | `/actuator/heapdump` | Download heap dump file |
| HTTP Trace | `/actuator/httptrace` | Recent HTTP requests |

### Profiling Tools

The application supports various profiling tools:

1. **Spring Boot Actuator** (Built-in) - Basic monitoring and metrics
2. **Java Flight Recorder (JFR)** - Low-overhead production profiling
3. **VisualVM** - Free development profiling tool
4. **JProfiler** - Advanced commercial profiling tool

### Elastic Cloud Integration

The application can export metrics to Elastic Cloud for centralized monitoring and visualization.

**Quick Setup:**

1. **Generate API Key** in Elastic Cloud Console → Security → API Keys
2. **Update `.env` file**:
   ```bash
   ELASTIC_METRICS_ENABLED=true
   ELASTIC_HOST=https://my-observability-project-f82b02.es.us-central1.gcp.elastic.cloud
   ELASTIC_PORT=443
   ELASTIC_API_KEY=your-api-key-here
   ELASTIC_CLOUD_ID=My_Observability_project:dXMtY2VudHJhbDEuZ2NwLmVsYXN0aWMuY2xvdWQkZjgyYjAyODJmNzgxNDM1OTlmZDE1Y2EzZmMwM2ZlMjQuZXMkZjgyYjAyODJmNzgxNDM1OTlmZDE1Y2EzZmMwM2ZlMjQua2I=
   ELASTIC_METRICS_INDEX=metrics
   ELASTIC_ENVIRONMENT=production
   ```
3. **Restart application** - Metrics will be automatically exported to Elastic Cloud

**Metrics Exported:**
- JVM metrics (memory, GC, threads, classes)
- HTTP request metrics
- Application metrics
- Database connection pool metrics
- Custom metrics

See [Elastic Cloud Integration Guide](reference/ELASTIC_CLOUD_INTEGRATION.md) for detailed setup and Kibana dashboard creation.

### Quick Profiling Examples

**Enable JFR Recording:**
```bash
# Find process ID
jps -l

# Start recording
jcmd <PID> JFR.start name=recording duration=60s filename=recording.jfr

# Stop and dump
jcmd <PID> JFR.stop name=recording
jcmd <PID> JFR.dump name=recording filename=recording.jfr
```

**VisualVM:**
```bash
# Start VisualVM (included with JDK)
jvisualvm

# Connect to local process automatically
```

See [Profiling Guide](reference/PROFILING_GUIDE.md) for comprehensive profiling instructions, performance analysis workflows, and best practices.

**For Performance Engineers**: See [Performance Engineering Guide](reference/PERFORMANCE_ENGINEERING_GUIDE.md) for detailed guidance on using Actuator endpoints to monitor, measure, and prevent performance bottlenecks in production.

## 📁 Project Structure

```
dualdborderservice/
├── src/
│   ├── main/
│   │   ├── java/com/dualdb/orderservice/
│   │   │   ├── config/              # Configuration classes
│   │   │   │   ├── DatabaseConfig.java
│   │   │   │   ├── ConditionalRepositoryConfig.java
│   │   │   │   ├── EnvironmentInitializer.java
│   │   │   │   └── SwaggerConfig.java
│   │   │   ├── controller/          # REST controllers
│   │   │   │   ├── OrderController.java
│   │   │   │   └── InventoryController.java
│   │   │   ├── dto/                 # Data Transfer Objects
│   │   │   │   ├── OrderDTO.java
│   │   │   │   └── InventoryDTO.java
│   │   │   ├── entity/
│   │   │   │   ├── mysql/           # MySQL entities
│   │   │   │   └── mongo/           # MongoDB documents
│   │   │   ├── mapper/             # MapStruct mappers
│   │   │   ├── repository/
│   │   │   │   ├── mysql/           # MySQL repositories
│   │   │   │   └── mongo/           # MongoDB repositories
│   │   │   ├── service/
│   │   │   │   └── impl/            # Service implementations
│   │   │   └── util/                # Utility classes
│   │   └── resources/
│   │       ├── application.yml      # Application configuration
│   │       └── db/                  # Database initialization scripts
│   └── test/
│       └── java/com/dualdb/orderservice/
│           ├── controller/          # Controller tests
│           ├── service/            # Service tests
│           └── util/               # Test utilities
├── reference/                       # Reference documentation and files
│   ├── database/                   # Database setup files
│   ├── postman/                    # Postman collection
│   └── *.md                        # Reference guides
├── .env.example                     # Environment variables template
├── pom.xml                          # Maven configuration
└── README.md                        # This file
```

## ⚙️ Configuration Details

### How Conditional Configuration Works

The application uses Spring Boot's conditional configuration to enable only the selected database:

#### 1. Database Auto-Configuration Exclusion

**File:** `DualDbOrderServiceApplication.java`

```java
@SpringBootApplication(exclude = {
    DataSourceAutoConfiguration.class,
    HibernateJpaAutoConfiguration.class,
    MongoAutoConfiguration.class,
    MongoDataAutoConfiguration.class,
    MongoRepositoriesAutoConfiguration.class
})
```

Both database auto-configurations are excluded globally to prevent conflicts.

#### 2. Conditional Re-Import

**File:** `DatabaseConfig.java`

```java
@Configuration
public class DatabaseConfig {
    
    @Configuration
    @ConditionalOnProperty(name = "app.database", havingValue = "mysql")
    @Import({DataSourceAutoConfiguration.class, HibernateJpaAutoConfiguration.class})
    static class MySqlConfiguration {}
    
    @Configuration
    @ConditionalOnProperty(name = "app.database", havingValue = "mongo")
    @Import({MongoAutoConfiguration.class, MongoDataAutoConfiguration.class, MongoRepositoriesAutoConfiguration.class})
    static class MongoConfiguration {}
}
```

Only the selected database's auto-configuration is imported.

#### 3. Conditional Repository Scanning

**File:** `ConditionalRepositoryConfig.java`

```java
@Configuration
public class ConditionalRepositoryConfig {
    
    @Configuration
    @ConditionalOnProperty(name = "app.database", havingValue = "mysql")
    @EnableJpaRepositories(basePackages = "com.dualdb.orderservice.repository.mysql")
    static class MySqlRepositoryConfiguration {}
    
    @Configuration
    @ConditionalOnProperty(name = "app.database", havingValue = "mongo")
    @EnableMongoRepositories(basePackages = "com.dualdb.orderservice.repository.mongo")
    static class MongoRepositoryConfiguration {}
}
```

Only repositories for the selected database are scanned and created.

### How Environment Config Loads Dynamically

**File:** `EnvironmentInitializer.java`

```java
public class EnvironmentInitializer implements ApplicationContextInitializer<ConfigurableApplicationContext> {
    @Override
    public void initialize(ConfigurableApplicationContext applicationContext) {
        // Loads .env file BEFORE Spring Boot processes application.yml
        Dotenv dotenv = Dotenv.configure().directory(".").load();
        // Converts to PropertySource with highest priority
        environment.getPropertySources().addFirst(dotenvPropertySource);
    }
}
```

**Registration:** `DualDbOrderServiceApplication.java`

```java
public static void main(String[] args) {
    SpringApplication app = new SpringApplication(DualDbOrderServiceApplication.class);
    app.addInitializers(new EnvironmentInitializer()); // Loads .env early
    app.run(args);
}
```

This ensures `.env` variables are available when Spring Boot resolves `${}` placeholders in `application.yml`.

## 🗄️ Database Setup

### Sample Data Files

**Location:** `reference/database/`

- **MySQL:** `mysql_setup.sql` - Complete database schema and sample data
- **MongoDB:** 
  - `mongodb_setup.js` - JavaScript setup script
  - `mongodb_data.json` - JSON data for import
  - `orders.json`, `order_items.json`, `inventory.json` - Separate collection data

### Database Setup Instructions

See [Database Setup Guide](reference/database/README_DATABASE_SETUP.md) for:
- MySQL setup steps
- MongoDB setup steps
- Sample data import
- Verification queries

### Query Reference

See [Query Reference Guide](reference/database/QUERY_REFERENCE.md) for:
- Common MySQL queries
- Common MongoDB queries
- Query equivalents between databases
- Analytics queries

## 🔧 Troubleshooting

### Common Issues

#### Issue: Application fails to start with "Bean not found"

**Solution:** Ensure `app.database` is set correctly in `.env` file and restart.

#### Issue: Environment variables not loading

**Solution:** 
1. Verify `.env` file exists in project root (same level as `pom.xml`)
2. Check file format (no spaces around `=`)
3. Restart application after changes

See [Environment Troubleshooting Guide](reference/ENV_TROUBLESHOOTING.md) for more.

#### Issue: Database connection fails

**Solution:**
1. Verify database is running
2. Check credentials in `.env` file
3. Test connection manually:
   ```bash
   # MySQL
   mysql -u username -p
   
   # MongoDB
   mongosh "mongodb+srv://..."
   ```

#### Issue: Tests fail

**Solution:**
1. Run `mvn clean test`
2. Check test reports in `target/surefire-reports/`
3. See [Testing Guide](reference/TESTING_GUIDE.md) for details

## 📖 Reference Documentation

All detailed guides, sample data files, and reference materials are organized in the `reference/` folder:

### Quick Access
- **[Quick Start Guide](reference/QUICK_START.md)** - 5-minute setup guide
- **[Reference Index](reference/README.md)** - Complete reference documentation index

### Database Documentation
- **[Database Setup Guide](reference/database/README_DATABASE_SETUP.md)** - Complete database setup instructions
- **[Query Reference](reference/database/QUERY_REFERENCE.md)** - MySQL and MongoDB query examples
- **Sample Data Files:**
  - `reference/database/mysql_setup.sql` - MySQL schema and data
  - `reference/database/mongodb_setup.js` - MongoDB setup script
  - `reference/database/mongodb_data.json` - Complete MongoDB data
  - `reference/database/orders.json`, `order_items.json`, `inventory.json` - Individual collections

### Configuration Documentation
- **[Environment Setup Guide](reference/ENV_SETUP.md)** - Environment variable configuration
- **[Environment Troubleshooting](reference/ENV_TROUBLESHOOTING.md)** - Common environment issues and solutions
- **[Database Switching Guide](reference/DATABASE_SWITCHING_GUIDE.md)** - How to switch between databases

### Testing Documentation
- **[Testing Guide](reference/TESTING_GUIDE.md)** - Unit testing instructions and best practices
- **[Test Report Guide](reference/TEST_REPORT_GUIDE.md)** - How to view and understand test reports

### Performance Documentation
- **[Profiling Guide](reference/PROFILING_GUIDE.md)** - Java profiling, performance analysis, and monitoring tools
- **[Performance Engineering Guide](reference/PERFORMANCE_ENGINEERING_GUIDE.md)** - Comprehensive guide for Performance Engineers on using Actuator endpoints to prevent bottlenecks

### API Testing
- **Postman Collection:** `reference/postman/Dual_DB_Order_Service.postman_collection.json`

## 🎯 Key Features Explained

### Order Status Values

- `PENDING` - Order is pending confirmation
- `CONFIRMED` - Order has been confirmed
- `SHIPPED` - Order has been shipped
- `DELIVERED` - Order has been delivered
- `CANCELLED` - Order has been cancelled

### Business Logic

- **Inventory Validation**: When creating an order, the system automatically validates inventory availability
- **Auto Inventory Update**: Inventory quantities are automatically decremented when orders are created
- **Order Number Generation**: Order numbers are auto-generated if not provided (format: `ORD-XXXXXXXX`)
- **Timestamp Management**: All timestamps (`createdAt`, `updatedAt`) are automatically managed

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add some amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📄 License

This project is licensed under the Apache License 2.0.

## 🙏 Acknowledgments

- Spring Boot team for the excellent framework
- MongoDB and MySQL communities
- All contributors and testers

---

**Happy Coding! 🚀**

For questions or issues, please open an issue on GitHub.
