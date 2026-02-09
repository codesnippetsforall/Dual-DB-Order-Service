# Database Switching Guide

This guide explains how to seamlessly switch between MySQL and MongoDB databases without code changes.

## Quick Switch Instructions

### To Switch to MySQL:
1. Open `.env` file (or `src/main/resources/application.yml`)
2. Set: `APP_DATABASE=mysql` (or `app.database=mysql` in YAML)
3. Ensure MySQL credentials are configured
4. Restart the application

### To Switch to MongoDB:
1. Open `.env` file (or `src/main/resources/application.yml`)
2. Set: `APP_DATABASE=mongo` (or `app.database=mongo` in YAML)
3. Ensure MongoDB credentials are configured
4. Restart the application

## How It Works

The application uses conditional configuration to automatically:
- Enable only the selected database's auto-configuration
- Scan only the selected database's repositories
- Create only the required repository beans
- Handle ID conversions automatically (MySQL Long ↔ MongoDB ObjectId)

## Configuration Files

### Main Application (`DualDbOrderServiceApplication.java`)
- Excludes both database auto-configurations globally
- They are conditionally re-enabled via `DatabaseConfig`

### Database Config (`DatabaseConfig.java`)
- Conditionally imports MySQL auto-configurations when `app.database=mysql`
- Conditionally imports MongoDB auto-configurations when `app.database=mongo`

### Repository Config (`ConditionalRepositoryConfig.java`)
- Enables JPA repositories for MySQL when `app.database=mysql`
- Enables MongoDB repositories when `app.database=mongo`

### Service Implementations
- Use optional dependency injection (`@Autowired(required = false)`)
- Check for null repositories before use
- Handle ID conversions using `MongoIdConverter`

## Troubleshooting

### Issue: "Bean of type 'XService' that could not be found"
**Solution**: Ensure `app.database` property is set correctly and restart the application.

### Issue: "Repository is not available"
**Solution**: Check that the correct database is running and accessible. Verify connection properties in `.env` file or `application.yml`.

### Issue: ID conversion errors
**Solution**: The `MongoIdConverter` utility handles this automatically. If issues persist, check that MongoDB ObjectIds are being converted correctly.

## Testing Both Databases

### Test with MySQL:
```env
APP_DATABASE=mysql
```
- Verify: `GET /api/orders` returns data
- Verify: `GET /api/inventory` returns data
- Verify: All CRUD operations work

### Test with MongoDB:
```env
APP_DATABASE=mongo
```
- Verify: `GET /api/orders` returns data
- Verify: `GET /api/inventory` returns data
- Verify: All CRUD operations work
- Verify: IDs are ObjectId strings (e.g., "69887cf59d40632aff515a7c")

## Important Notes

1. **Always restart** the application after changing `app.database`
2. **Database must be running** before starting the application
3. **Sample data** should be loaded in the selected database
4. **Port remains 8085** (or configured port) regardless of database type
5. **API endpoints** work identically for both databases

## Verification Checklist

After switching databases, verify:
- [ ] Application starts without errors
- [ ] `GET /api/orders` returns data
- [ ] `GET /api/inventory` returns data
- [ ] `GET /api/orders/{id}` works (use ID from previous call)
- [ ] `GET /api/inventory/{id}` works (use ID from previous call)
- [ ] `POST /api/orders` creates new order
- [ ] `POST /api/inventory` creates new inventory item
- [ ] Swagger UI is accessible at `/swagger-ui.html`
