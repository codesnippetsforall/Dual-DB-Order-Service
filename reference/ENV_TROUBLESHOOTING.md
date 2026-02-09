# Environment Variables Troubleshooting Guide

If environment variables from `.env` file are not being loaded, follow these steps:

## Quick Fix Steps

### Step 1: Verify .env File Location
The `.env` file **must** be in the project root directory (same level as `pom.xml`):

```
dualdborderservice/
├── .env                    ← Must be here!
├── pom.xml
├── src/
└── target/
```

**Check:**
```bash
# Windows PowerShell
Get-ChildItem .env

# Windows CMD
dir .env

# Linux/Mac
ls -la .env
```

### Step 2: Verify .env File Format
Ensure your `.env` file has the correct format:

```env
# Correct format (no spaces around =)
APP_DATABASE=mysql
MYSQL_USERNAME=your_username
MYSQL_PASSWORD=your_password

# Wrong format (spaces will cause issues)
APP_DATABASE = mysql
MYSQL_USERNAME = your_username
```

### Step 3: Check Application Logs
When you start the application, look for these log messages:

```
INFO  - Loading .env file from project root: D:\learning\java\dualdborderservice\.env
INFO  - Successfully loaded X environment variables from .env file
```

If you see:
```
WARN  - Could not load .env file: ...
```
Then the `.env` file is not being found.

## Common Issues and Solutions

### Issue 1: .env File Not Found

**Symptoms:**
- Log shows "Could not load .env file"
- Application uses default values from `application.yml`

**Solutions:**

1. **Verify file location:**
   ```bash
   # Run from project root (where pom.xml is)
   cd d:\learning\java\dualdborderservice
   mvn spring-boot:run
   ```

2. **Check file name:**
   - Must be exactly `.env` (not `env`, `.env.txt`, or `env.txt`)
   - On Windows, ensure it's not hidden as `.env.txt`

3. **Create .env file if missing:**
   ```bash
   # Copy from example
   copy .env.example .env
   ```

### Issue 2: Environment Variables Not Overriding Defaults

**Symptoms:**
- `.env` file is loaded (see logs)
- But application still uses default values

**Solutions:**

1. **Check variable names match exactly:**
   ```env
   # In .env file
   APP_DATABASE=mysql
   MYSQL_USERNAME=myuser
   MYSQL_PASSWORD=mypass
   ```
   
   ```yaml
   # In application.yml
   app:
     database: ${APP_DATABASE:mysql}  # Must match exactly
   spring:
     datasource:
       username: ${MYSQL_USERNAME:YOUR_MYSQL_USERNAME}  # Must match exactly
   ```

2. **Restart the application** after changing `.env` file

3. **Check for typos** in variable names (case-sensitive!)

### Issue 3: PowerShell Environment Variables Not Working

**Symptoms:**
- Set variables in PowerShell: `$env:MYSQL_USERNAME="test"`
- Application doesn't pick them up

**Solutions:**

1. **Set variables in the same PowerShell session:**
   ```powershell
   # Set variables
   $env:APP_DATABASE="mysql"
   $env:MYSQL_USERNAME="myuser"
   $env:MYSQL_PASSWORD="mypass"
   
   # Then run (in same session)
   mvn spring-boot:run
   ```

2. **Use .env file instead** (recommended):
   ```bash
   # Create .env file
   copy .env.example .env
   # Edit .env with your values
   # Run application
   mvn spring-boot:run
   ```

3. **Set system-wide environment variables:**
   ```powershell
   # Set permanently (requires admin)
   [System.Environment]::SetEnvironmentVariable("MYSQL_USERNAME", "myuser", "User")
   ```

### Issue 4: Database Connection Fails with "Access Denied"

**Symptoms:**
- Error: `Access denied for user 'xxx'@'localhost'`
- Suggests wrong username/password

**Solutions:**

1. **Verify credentials in .env:**
   ```env
   MYSQL_USERNAME=your_actual_username
   MYSQL_PASSWORD=your_actual_password
   ```

2. **Test MySQL connection manually:**
   ```bash
   mysql -u your_username -p
   # Enter password when prompted
   ```

3. **Check MySQL user permissions:**
   ```sql
   -- In MySQL
   SELECT user, host FROM mysql.user WHERE user='your_username';
   ```

4. **Verify .env file is being loaded:**
   - Check application logs for "Successfully loaded X environment variables"
   - Add a test variable and verify it's picked up

### Issue 5: Running from IDE vs Command Line

**Symptoms:**
- Works from command line but not IDE
- Or vice versa

**Solutions:**

1. **If running from IDE (IntelliJ/Eclipse):**
   - Ensure working directory is set to project root
   - Or set environment variables in IDE run configuration
   - Or use `.env` file (recommended)

2. **If running from command line:**
   - Always run from project root: `cd d:\learning\java\dualdborderservice`
   - Then: `mvn spring-boot:run`

## Verification Steps

### Step 1: Verify .env File Exists
```bash
# Windows PowerShell
Test-Path .env

# Should return: True
```

### Step 2: Verify File Contents
```bash
# Windows PowerShell
Get-Content .env

# Should show your environment variables
```

### Step 3: Check Application Logs
Look for these log messages when starting:
```
INFO  - Loading .env file from project root: ...
INFO  - Successfully loaded X environment variables from .env file
DEBUG - Loaded APP_DATABASE = mysql
DEBUG - Loaded MYSQL_USERNAME = your_username
```

### Step 4: Test with a Simple Variable
Add a test variable to `.env`:
```env
TEST_VAR=hello_world
```

In `application.yml`, add:
```yaml
test:
  value: ${TEST_VAR:default_value}
```

Check logs to see if it's loaded.

## Alternative: Using System Environment Variables

If `.env` file doesn't work, you can use system environment variables:

### Windows PowerShell:
```powershell
$env:APP_DATABASE="mysql"
$env:MYSQL_USERNAME="myuser"
$env:MYSQL_PASSWORD="mypass"
mvn spring-boot:run
```

### Windows CMD:
```cmd
set APP_DATABASE=mysql
set MYSQL_USERNAME=myuser
set MYSQL_PASSWORD=mypass
mvn spring-boot:run
```

### Linux/Mac:
```bash
export APP_DATABASE=mysql
export MYSQL_USERNAME=myuser
export MYSQL_PASSWORD=mypass
mvn spring-boot:run
```

## Still Not Working?

1. **Check application logs** for detailed error messages
2. **Verify .env file format** (no spaces, correct variable names)
3. **Ensure you're running from project root**
4. **Try system environment variables** as a workaround
5. **Check Spring Boot documentation** for environment variable precedence

## Priority Order

Spring Boot loads properties in this order (highest to lowest priority):
1. System properties (`-Dproperty=value`)
2. System environment variables (`export VAR=value`)
3. `.env` file (via EnvironmentInitializer)
4. `application.yml` defaults

This means:
- System environment variables override `.env` file
- `.env` file overrides `application.yml` defaults
- If variable is not found, default from `application.yml` is used
