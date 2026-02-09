# Quick Start Guide

This is a condensed quick start guide. For detailed information, see the main [README.md](../README.md).

## 🚀 5-Minute Setup

### Step 1: Clone and Build
```bash
git clone <repository-url>
cd dualdborderservice
mvn clean install
```

### Step 2: Configure Environment
```bash
# Copy and edit .env file
cp .env.example .env
# Edit .env with your database credentials
```

### Step 3: Setup Database

**MySQL:**
```bash
mysql -u root -p < reference/database/mysql_setup.sql
```

**MongoDB:**
```bash
# Import data using MongoDB Compass or mongosh
# See reference/database/README_DATABASE_SETUP.md for details
```

### Step 4: Run Application
```bash
mvn spring-boot:run
```

### Step 5: Access Swagger
Open browser: `http://localhost:8085/swagger-ui.html`

## 📋 Quick Reference

### Switch Database
Edit `.env` file:
```env
APP_DATABASE=mysql  # or mongo
```
Restart application.

### Run Tests
```bash
mvn test
mvn surefire-report:report  # Generate HTML report
start target\site\surefire-report.html  # View report
```

### Import Postman Collection
1. Open Postman
2. Import: `reference/postman/Dual_DB_Order_Service.postman_collection.json`
3. Set `baseUrl` = `http://localhost:8085`

## 🔗 Quick Links

- **Main README**: [../README.md](../README.md)
- **Database Setup**: [database/README_DATABASE_SETUP.md](database/README_DATABASE_SETUP.md)
- **Environment Setup**: [ENV_SETUP.md](ENV_SETUP.md)
- **Testing Guide**: [TESTING_GUIDE.md](TESTING_GUIDE.md)
