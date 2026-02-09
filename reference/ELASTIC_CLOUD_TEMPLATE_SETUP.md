# Elastic Cloud Index Template Setup Guide

This guide provides step-by-step instructions for manually creating the index template in Elastic Cloud when automatic template creation fails.

## Quick Fix

If you're seeing the error:
```
ERROR i.m.elastic.LegacyIndexTemplateCreator : Could not create index template in Elastic
```

**Quick Solution:**
1. Set `ELASTIC_AUTO_CREATE_INDEX=false` in your `.env` file (optional - this disables index creation, not template creation)
2. Create the template manually using Kibana Dev Tools (see below)
3. Restart your application

**Note**: Micrometer Elastic handles template creation automatically. The `ELASTIC_AUTO_CREATE_INDEX` property controls index creation, not template creation. If template creation fails, you must create it manually.

## Step-by-Step Instructions

### Step 1: Access Kibana Dev Tools

1. **Log in to Elastic Cloud**
   - Go to [https://cloud.elastic.co/](https://cloud.elastic.co/)
   - Sign in with your credentials

2. **Open Kibana**
   - Click on your deployment
   - Click **Open Kibana** button

3. **Navigate to Dev Tools**
   - Click the **☰** (hamburger) menu in the top left
   - Go to **Management** → **Dev Tools**
   - Or use direct link: **Analytics** → **Dev Tools**

### Step 2: Create Index Template

In the **Console** tab, you'll see a command editor. Copy and paste the following command:

```json
PUT _index_template/metrics-template
{
  "index_patterns": ["metrics-*"],
  "template": {
    "settings": {
      "number_of_shards": 1,
      "number_of_replicas": 0
    },
    "mappings": {
      "properties": {
        "@timestamp": {
          "type": "date"
        },
        "metric.name": {
          "type": "keyword"
        },
        "metric.value": {
          "type": "double"
        },
        "application": {
          "type": "keyword"
        },
        "environment": {
          "type": "keyword"
        },
        "statistic": {
          "type": "keyword"
        }
      }
    }
  },
  "priority": 200,
  "version": 1
}
```

### Step 3: Execute Command

1. Click the **▶ Play** button (green triangle) next to the command
2. Or press `Ctrl+Enter` (Windows/Linux) or `Cmd+Enter` (Mac)

### Step 4: Verify Success

You should see a response like:

```json
{
  "acknowledged": true
}
```

If you see an error, check:
- You're logged in with appropriate permissions
- The template name doesn't already exist
- Your API key/user has `manage_index_templates` permission

### Step 5: Verify Template

Verify the template was created:

```json
GET _index_template/metrics-template
```

You should see the template configuration in the response.

### Step 6: Create Initial Index (Optional but Recommended)

Create the initial index to ensure everything is ready:

```json
PUT /metrics-2026.02.08
{
  "settings": {
    "number_of_shards": 1,
    "number_of_replicas": 0
  }
}
```

**Note**: Replace `2026.02.08` with today's date in `yyyy.MM.dd` format.

### Step 7: Update Application Configuration (Optional)

If you want to disable automatic index creation (not template creation), update your `.env` file:

```bash
# Disable automatic index creation (optional)
ELASTIC_AUTO_CREATE_INDEX=false
```

**Note**: Template creation is handled automatically by Micrometer and cannot be disabled via configuration. If template creation fails, you must create it manually as shown above.

### Step 8: Restart Application

Restart your Spring Boot application:

```bash
mvn spring-boot:run
```

The application should now successfully push metrics to Elastic Cloud without template creation errors.

## Alternative: Minimal Template

If you prefer a simpler template without specific field mappings:

```json
PUT _index_template/metrics-template
{
  "index_patterns": ["metrics-*"],
  "template": {
    "settings": {
      "number_of_shards": 1,
      "number_of_replicas": 0
    },
    "mappings": {
      "properties": {
        "@timestamp": {
          "type": "date"
        }
      }
    }
  },
  "priority": 200
}
```

## Troubleshooting

### Error: "index_template [metrics-template] already exists"

**Solution**: Delete the existing template first:

```json
DELETE _index_template/metrics-template
```

Then create it again.

### Error: "insufficient permissions"

**Solution**: 
1. Check your API key permissions
2. Ensure you have `manage_index_templates` privilege
3. Or use a user with admin privileges

### Error: "template validation failed"

**Solution**: 
1. Check the JSON syntax
2. Ensure all required fields are present
3. Try the minimal template version

### Template Created But Metrics Still Not Appearing

**Check**:
1. Verify index pattern matches: `metrics-*`
2. Check if indices are being created: `GET _cat/indices/metrics-*`
3. Verify API key has `write` permission
4. Check application logs for connection errors

## Verify Metrics Are Being Indexed

After creating the template and restarting the application:

1. **Check Indices**:
   ```json
   GET _cat/indices/metrics-*?v
   ```

2. **Check Documents**:
   ```json
   GET /metrics-*/_search
   {
     "size": 10
   }
   ```

3. **Check in Kibana Discover**:
   - Go to **Analytics** → **Discover**
   - Create index pattern: `metrics-*`
   - Select `@timestamp` as time field
   - You should see metrics documents appearing

## API Key Permissions Required

For the application to work properly, your API key needs:

- **`monitor`** - Read cluster state
- **`manage_index_templates`** - Create/update index templates (if not disabling auto-creation)
- **`manage`** - Create indices
- **`write`** - Write metrics data

## Summary

1. ✅ Access Kibana Dev Tools
2. ✅ Create index template using `PUT _index_template/metrics-template`
3. ✅ Verify template creation
4. ✅ (Optional) Set `ELASTIC_AUTO_CREATE_INDEX=false` in `.env` if you want to disable automatic index creation
5. ✅ Restart application
6. ✅ Verify metrics are being indexed

After completing these steps, your application should successfully push metrics to Elastic Cloud without template creation errors.
