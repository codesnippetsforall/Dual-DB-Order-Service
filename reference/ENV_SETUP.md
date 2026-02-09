# Environment Variables Setup Guide

This guide explains how to configure the application using environment variables for secure credential management.

## Quick Start

1. **Copy the example file:**
   ```bash
   cp .env.example .env
   ```

2. **Edit `.env` with your credentials:**
   ```env
   APP_DATABASE=mysql
   MYSQL_USERNAME=your_username
   MYSQL_PASSWORD=your_password
   ```

3. **Run the application:**
   ```bash
   mvn spring-boot:run
   ```

The `.env` file is automatically loaded at startup and is already excluded from Git.

## Environment Variables Reference

### Application Configuration

| Variable | Description | Default | Example |
|----------|-------------|---------|---------|
| `APP_DATABASE` | Database type: `mysql` or `mongo` | `mysql` | `mysql` |
| `SERVER_PORT` | Application server port | `8085` | `8085` |
| `SPRING_APP_NAME` | Spring application name | `dual-db-order-service` | `dual-db-order-service` |

### MySQL Configuration (when APP_DATABASE=mysql)

| Variable | Description | Default | Example |
|----------|-------------|---------|---------|
| `MYSQL_URL` | MySQL JDBC connection URL | `jdbc:mysql://localhost:3306/YOUR_DATABASE_NAME` | `jdbc:mysql://localhost:3306/mydb` |
| `MYSQL_USERNAME` | MySQL username | `YOUR_MYSQL_USERNAME` | `root` |
| `MYSQL_PASSWORD` | MySQL password | `YOUR_MYSQL_PASSWORD` | `mypassword` |
| `MYSQL_DDL_AUTO` | Hibernate DDL mode | `update` | `update`, `create`, `validate`, `none` |
| `MYSQL_SHOW_SQL` | Show SQL queries in logs | `true` | `true`, `false` |
| `MYSQL_FORMAT_SQL` | Format SQL queries | `true` | `true`, `false` |

### MongoDB Configuration (when APP_DATABASE=mongo)

| Variable | Description | Default | Example |
|----------|-------------|---------|---------|
| `MONGODB_URI` | MongoDB connection URI | (see .env.example) | `mongodb+srv://user:pass@cluster.mongodb.net/db` |
| `MONGODB_DATABASE` | MongoDB database name | `order_db` | `order_db` |

## Configuration Methods

### Method 1: .env File (Recommended for Local Development)

1. Copy `.env.example` to `.env`:
   ```bash
   cp .env.example .env
   ```

2. Edit `.env` with your credentials:
   ```env
   APP_DATABASE=mysql
   MYSQL_USERNAME=myuser
   MYSQL_PASSWORD=mypassword
   MYSQL_URL=jdbc:mysql://localhost:3306/mydb
   ```

3. The `.env` file is automatically loaded by `DotEnvConfig` at startup.

**Advantages:**
- Easy to manage locally
- Not committed to Git (already in `.gitignore`)
- Supports all environment variables
- Works across different operating systems

### Method 2: System Environment Variables (Recommended for Production)

Set environment variables in your system:

**Windows (PowerShell):**
```powershell
$env:APP_DATABASE="mysql"
$env:MYSQL_USERNAME="myuser"
$env:MYSQL_PASSWORD="mypassword"
```

**Windows (Command Prompt):**
```cmd
set APP_DATABASE=mysql
set MYSQL_USERNAME=myuser
set MYSQL_PASSWORD=mypassword
```

**Linux/Mac:**
```bash
export APP_DATABASE=mysql
export MYSQL_USERNAME=myuser
export MYSQL_PASSWORD=mypassword
```

**Advantages:**
- More secure for production
- Works with containerization (Docker, Kubernetes)
- No file management needed
- Standard approach for cloud deployments

### Method 3: Direct Configuration in application.yml

You can also edit `src/main/resources/application.yml` directly:

```yaml
app:
  database: mysql

spring:
  datasource:
    url: jdbc:mysql://localhost:3306/mydb
    username: myuser
    password: mypassword
```

**Note:** This method is less secure as credentials are stored in version control.

## Priority Order

Environment variables are loaded in the following priority order (highest to lowest):

1. **System Environment Variables** (highest priority)
2. **.env file** (loaded by DotEnvConfig)
3. **application.yml defaults** (lowest priority)

This means:
- If you set `MYSQL_USERNAME` as a system environment variable, it will override `.env` file
- If you set `MYSQL_USERNAME` in `.env` file, it will override `application.yml` default
- If neither is set, `application.yml` default value is used

## Examples

### Example 1: Local Development with MySQL

**.env file:**
```env
APP_DATABASE=mysql
MYSQL_URL=jdbc:mysql://localhost:3306/order_db
MYSQL_USERNAME=root
MYSQL_PASSWORD=rootpassword
MYSQL_SHOW_SQL=true
```

### Example 2: Production with MongoDB

**System Environment Variables:**
```bash
export APP_DATABASE=mongo
export MONGODB_URI=mongodb+srv://prod_user:prod_pass@cluster.mongodb.net/order_db
export MONGODB_DATABASE=order_db
export SERVER_PORT=8080
```

### Example 3: Docker Deployment

**docker-compose.yml:**
```yaml
services:
  app:
    image: dualdborderservice:latest
    environment:
      - APP_DATABASE=mysql
      - MYSQL_URL=jdbc:mysql://db:3306/order_db
      - MYSQL_USERNAME=app_user
      - MYSQL_PASSWORD=${MYSQL_PASSWORD}
    ports:
      - "8085:8085"
```

## Security Best Practices

1. **Never commit `.env` file** - It's already in `.gitignore`
2. **Use strong passwords** - Especially for production databases
3. **Rotate credentials regularly** - Update passwords periodically
4. **Use different credentials** - Separate dev, staging, and production
5. **Restrict file permissions** - On Linux/Mac: `chmod 600 .env`
6. **Use secrets management** - For production, consider using:
   - AWS Secrets Manager
   - HashiCorp Vault
   - Kubernetes Secrets
   - Azure Key Vault

## Troubleshooting

### Issue: Environment variables not loading

**Solution:**
1. Check that `.env` file exists in project root
2. Verify variable names match exactly (case-sensitive)
3. Restart the application after changing `.env`
4. Check logs for DotEnvConfig messages

### Issue: Wrong database connection

**Solution:**
1. Verify `APP_DATABASE` is set correctly (`mysql` or `mongo`)
2. Check database credentials are correct
3. Ensure database is running and accessible
4. Verify connection URLs are properly formatted

### Issue: Port conflicts

**Solution:**
1. Change `SERVER_PORT` in `.env` or environment variables
2. Or edit `application.yml` directly
3. Ensure port is not already in use

## Migration from application.properties

If you're migrating from `application.properties`:

1. **Old way (application.properties):**
   ```properties
   app.database=mysql
   spring.datasource.username=myuser
   spring.datasource.password=mypassword
   ```

2. **New way (.env file):**
   ```env
   APP_DATABASE=mysql
   MYSQL_USERNAME=myuser
   MYSQL_PASSWORD=mypassword
   ```

3. **Or keep using application.yml:**
   ```yaml
   app:
     database: ${APP_DATABASE:mysql}
   spring:
     datasource:
       username: ${MYSQL_USERNAME:myuser}
       password: ${MYSQL_PASSWORD:mypassword}
   ```

The application now uses `application.yml` which supports both environment variables and direct configuration.
