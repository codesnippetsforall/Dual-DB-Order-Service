# Elastic Cloud Integration Guide

This guide explains how to integrate your Spring Boot application with Elastic Cloud to push metrics, JVM metrics, and application performance data.

## Table of Contents

1. [Overview](#overview)
2. [Prerequisites](#prerequisites)
3. [Setup Steps](#setup-steps)
4. [Configuration](#configuration)
5. [API Key Generation](#api-key-generation)
6. [Verification](#verification)
7. [Viewing Metrics in Kibana](#viewing-metrics-in-kibana)
8. [Troubleshooting](#troubleshooting)

---

## Overview

Elastic Cloud integration allows you to:
- **Push Metrics**: JVM metrics, application metrics, HTTP request metrics
- **Monitor Performance**: Track application performance over time
- **Visualize Data**: Create dashboards in Kibana
- **Alerting**: Set up alerts based on metric thresholds
- **Distributed Tracing**: (Optional) Use Elastic APM for distributed tracing

## Prerequisites

- Elastic Cloud account with active deployment
- Elastic Cloud endpoint and credentials
- API Key with appropriate permissions

## Setup Steps

### Step 1: Generate Elastic API Key

1. Log in to [Elastic Cloud Console](https://cloud.elastic.co/)
2. Navigate to your deployment
3. Go to **Security** → **API Keys**
4. Click **Create API Key**
5. Set permissions:
   - **Name**: `spring-boot-metrics`
   - **Expiration**: Set as needed (or leave blank for no expiration)
   - **Privileges**: 
     - `monitor` (for reading cluster state)
     - `manage` (for creating indices)
     - `write` (for writing metrics)
6. **Copy the API Key** (you won't be able to see it again)

### Step 2: Configure Environment Variables

Update your `.env` file with Elastic Cloud credentials:

```bash
# Enable Elastic metrics export
ELASTIC_METRICS_ENABLED=true

# Elastic Cloud Endpoint
ELASTIC_HOST=https://my-observability-project-f82b02.es.us-central1.gcp.elastic.cloud
ELASTIC_PORT=443

# Elastic Cloud ID
ELASTIC_CLOUD_ID=My_Observability_project:dXMtY2VudHJhbDEuZ2NwLmVsYXN0aWMuY2xvdWQkZjgyYjAyODJmNzgxNDM1OTlmZDE1Y2EzZmMwM2ZlMjQuZXMkZjgyYjAyODJmNzgxNDM1OTlmZDE1Y2EzZmMwM2ZlMjQua2I=

# Elastic API Key (from Step 1)
ELASTIC_API_KEY=your-api-key-here

# Metrics Index Name
ELASTIC_METRICS_INDEX=metrics

# Environment Tag
ELASTIC_ENVIRONMENT=production
```

### Step 3: Restart Application

After updating `.env`, restart your application:

```bash
mvn spring-boot:run
```

Or if running from JAR:

```bash
java -jar target/dualdborderservice-1.0.0.jar
```

## Configuration

### Application Configuration (`application.yml`)

The Elastic metrics export is configured in `application.yml`:

```yaml
management:
  metrics:
    export:
      elastic:
        enabled: ${ELASTIC_METRICS_ENABLED:false}
        host: ${ELASTIC_HOST:https://my-observability-project-f82b02.es.us-central1.gcp.elastic.cloud}
        port: ${ELASTIC_PORT:443}
        api-key: ${ELASTIC_API_KEY:}
        index: ${ELASTIC_METRICS_INDEX:metrics}
        index-date-format: yyyy.MM.dd
        timestamp-field-name: "@timestamp"
        auto-create-index: true
        protocol: https
        connect-timeout: 5s
        read-timeout: 10s
        batch-size: 1000
        step: 60s
    tags:
      application: ${spring.application.name}
      environment: ${ELASTIC_ENVIRONMENT:development}
```

### Configuration Parameters

| Parameter | Description | Default |
|-----------|-------------|---------|
| `enabled` | Enable/disable Elastic metrics export | `false` |
| `host` | Elastic Cloud endpoint (without path) | - |
| `port` | Elastic Cloud port | `443` |
| `api-key` | Elastic API key for authentication | - |
| `index` | Base name for metrics index | `metrics` |
| `index-date-format` | Date format for index suffix | `yyyy.MM.dd` |
| `step` | Metrics collection interval | `60s` |
| `batch-size` | Number of metrics per batch | `1000` |

## API Key Generation

### Method 1: Elastic Cloud Console (Recommended)

1. Log in to Elastic Cloud
2. Select your deployment
3. Go to **Security** → **API Keys**
4. Click **Create API Key**
5. Set name and permissions
6. Copy the generated key

### Method 2: Using Elasticsearch API

```bash
curl -X POST "https://my-observability-project-f82b02.es.us-central1.gcp.elastic.cloud:443/_security/api_key" \
  -H "Content-Type: application/json" \
  -u "elastic:YOUR_PASSWORD" \
  -d '{
    "name": "spring-boot-metrics",
    "expiration": "365d",
    "role_descriptors": {
      "metrics_writer": {
        "cluster": ["monitor", "manage"],
        "index": [{
          "names": ["metrics-*"],
          "privileges": ["write", "create_index"]
        }]
      }
    }
  }'
```

## Verification

### Check Application Logs

After starting the application, check logs for Elastic connection:

```
INFO  c.d.o.DualDbOrderServiceApplication : Started DualDbOrderServiceApplication
INFO  i.m.r.elastic.ElasticMeterRegistry : Publishing metrics to Elastic at https://...
```

### Verify Metrics Endpoint

Check that metrics are being collected:

```bash
curl http://localhost:8085/actuator/metrics
```

### Verify Elastic Connection

Check Elastic Cloud deployment for incoming metrics:

1. Log in to Elastic Cloud
2. Go to **Stack Monitoring** → **Metrics**
3. Look for metrics from your application

## Viewing Metrics in Kibana

### Step 1: Access Kibana

1. Log in to Elastic Cloud Console
2. Click **Open Kibana** for your deployment
3. Navigate to **Analytics** → **Discover**

### Step 2: Create Index Pattern

1. Go to **Stack Management** → **Index Patterns**
2. Click **Create Index Pattern**
3. Enter pattern: `metrics-*`
4. Select **@timestamp** as time field
5. Click **Create Index Pattern**

### Step 3: View Metrics

1. Go to **Analytics** → **Discover**
2. Select `metrics-*` index pattern
3. Filter by:
   - `application:dual-db-order-service`
   - `environment:production` (or your environment)

### Step 4: Create Visualizations

#### JVM Memory Usage

1. Go to **Visualize** → **Create Visualization**
2. Select **Line Chart**
3. Configure:
   - **Y-Axis**: `jvm.memory.used` (Average)
   - **X-Axis**: `@timestamp` (Date Histogram)
   - **Split Series**: `jvm.memory.area` (Terms)

#### HTTP Request Rate

1. Create **Line Chart**
2. Configure:
   - **Y-Axis**: `http.server.requests` (Count)
   - **X-Axis**: `@timestamp` (Date Histogram)
   - **Split Series**: `status` (Terms)

#### Application Metrics Dashboard

1. Go to **Dashboard** → **Create Dashboard**
2. Add visualizations:
   - JVM Memory Usage
   - HTTP Request Rate
   - CPU Usage
   - Thread Count
   - Database Connection Pool

### Sample Kibana Queries

#### Find All Metrics for Application

```
application:"dual-db-order-service"
```

#### Filter by Metric Name

```
metric.name:"jvm.memory.used"
```

#### Filter by Environment

```
environment:"production" AND application:"dual-db-order-service"
```

#### JVM Metrics Only

```
metric.name:/jvm\.*/
```

#### HTTP Request Metrics

```
metric.name:/http\.server\.requests/
```

## Metrics Exported

The following metrics are automatically exported to Elastic Cloud:

### JVM Metrics

- `jvm.memory.used` - Memory usage
- `jvm.memory.max` - Maximum memory
- `jvm.memory.committed` - Committed memory
- `jvm.gc.pause` - GC pause time
- `jvm.threads.live` - Active threads
- `jvm.threads.daemon` - Daemon threads
- `jvm.classes.loaded` - Loaded classes
- `jvm.classes.unloaded` - Unloaded classes

### Application Metrics

- `http.server.requests` - HTTP request metrics
- `process.cpu.usage` - CPU usage
- `process.uptime` - Application uptime
- `system.cpu.usage` - System CPU usage

### Database Metrics (if using HikariCP)

- `hikaricp.connections.active` - Active connections
- `hikaricp.connections.idle` - Idle connections
- `hikaricp.connections.pending` - Pending connections

### Custom Metrics

Any custom metrics you add using `MeterRegistry` will also be exported.

## Manual Index Template Creation

If automatic template creation fails, you can create the index template manually in Elastic Cloud.

### Step 1: Access Kibana Dev Tools

1. Log in to [Elastic Cloud Console](https://cloud.elastic.co/)
2. Click **Open Kibana** for your deployment
3. Navigate to **Management** → **Dev Tools** (or **Analytics** → **Dev Tools**)

### Step 2: Create Index Template

Copy and paste the following command in the **Console** tab:

```json
PUT _index_template/metrics-template
{
  "index_patterns": ["metrics-*"],
  "template": {
    "settings": {
      "number_of_shards": 1,
      "number_of_replicas": 0,
      "index.lifecycle.name": "metrics-policy",
      "index.lifecycle.rollover_alias": "metrics"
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
        },
        "tag": {
          "type": "object",
          "enabled": false
        }
      }
    }
  },
  "priority": 200,
  "version": 1
}
```

Click the **Play** button (▶) to execute the command.

**Expected Response:**
```json
{
  "acknowledged": true
}
```

### Step 3: Verify Template Creation

Verify the template was created:

```json
GET _index_template/metrics-template
```

### Step 4: Create Initial Index (Optional)

Create the initial index to ensure it's ready:

```json
PUT /metrics-2026.02.08
{
  "settings": {
    "number_of_shards": 1,
    "number_of_replicas": 0
  }
}
```

### Step 5: Update Configuration (Optional)

If you want to disable automatic index creation, set in your `.env` file:

```bash
ELASTIC_AUTO_CREATE_INDEX=false
```

**Note**: This controls index creation, not template creation. Template creation is handled automatically by Micrometer and cannot be disabled via configuration. If template creation fails, you must create it manually.

### Alternative: Simple Index Template (Minimal)

If the above template is too complex, use this minimal version:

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

### Issue: Metrics Not Appearing in Elastic Cloud

**Symptoms**: Application starts but no metrics in Elastic Cloud

**Solutions**:
1. **Check API Key**: Verify API key is correct and has proper permissions
2. **Check Network**: Ensure application can reach Elastic Cloud endpoint
3. **Check Logs**: Look for errors in application logs
4. **Verify Configuration**: Ensure `ELASTIC_METRICS_ENABLED=true` in `.env`
5. **Check Index**: Verify index is being created in Elasticsearch

### Issue: Authentication Errors

**Symptoms**: `401 Unauthorized` or `403 Forbidden` errors

**Solutions**:
1. **Regenerate API Key**: Create new API key with proper permissions
2. **Check Permissions**: Ensure API key has `write` and `manage` privileges
3. **Verify Endpoint**: Check Elastic Cloud endpoint is correct

### Issue: Connection Timeout

**Symptoms**: `Connection timeout` errors

**Solutions**:
1. **Check Network**: Ensure firewall allows outbound HTTPS to Elastic Cloud
2. **Increase Timeout**: Update `connect-timeout` and `read-timeout` in `application.yml`
3. **Check Proxy**: If behind proxy, configure proxy settings

### Issue: Metrics Index Not Created

**Symptoms**: Metrics not appearing, index doesn't exist

**Solutions**:
1. **Enable Auto-Create**: Ensure `auto-create-index: true` in configuration
2. **Check Permissions**: API key needs `manage` privilege
3. **Manual Creation**: Create index manually in Kibana Dev Tools:
   ```json
   PUT /metrics-*
   {
     "settings": {
       "number_of_shards": 1,
       "number_of_replicas": 0
     }
   }
   ```

### Issue: Elastic Connection Attempts When Disabled

**Symptoms**: Error message `Could not create index template in Elastic` or `Connection refused` even when `ELASTIC_METRICS_ENABLED=false`

**Cause**: Spring Boot may still try to initialize the Elastic registry even when disabled, or the configuration is not being read correctly.

**Solution**: The application now uses conditional configuration (`ElasticMetricsConfig`) to prevent Elastic registry initialization when disabled. Ensure:

1. **Check `.env` file**:
   ```bash
   ELASTIC_METRICS_ENABLED=false
   ```

2. **Restart the application** after changing `.env`:
   ```bash
   mvn spring-boot:run
   ```

3. **Verify configuration**:
   ```bash
   # Check if Elastic registry is created (should return 404 when disabled)
   curl http://localhost:8085/actuator/metrics/elastic
   ```

If the issue persists, check application logs to ensure the `.env` file is being loaded correctly.

### Issue: Index Template Creation Failed

**Symptoms**: Error message `Could not create index template in Elastic`

**Cause**: Elastic Cloud may restrict automatic template creation, or API key lacks `manage_index_templates` permission.

**Solution 1: Disable Automatic Index Creation**

Set in `.env`:
```bash
ELASTIC_AUTO_CREATE_INDEX=false
```

**Note**: Micrometer Elastic doesn't have a separate `auto-create-index-template` property. Template creation is handled automatically by Micrometer. If template creation fails, create it manually (see below).

**Solution 2: Create Index Template Manually in Elastic Cloud**

Follow the steps in [Manual Index Template Creation](#manual-index-template-creation) section below.

### Debug Mode

Enable debug logging for Elastic metrics:

Add to `application.yml`:

```yaml
logging:
  level:
    io.micrometer.registry.elastic: DEBUG
```

## Advanced Configuration

### Custom Metric Tags

Add custom tags in `application.yml`:

```yaml
management:
  metrics:
    tags:
      application: ${spring.application.name}
      environment: ${ELASTIC_ENVIRONMENT:development}
      region: ${ELASTIC_REGION:us-central1}
      version: ${APP_VERSION:1.0.0}
```

### Multiple Environments

Use different indices for different environments:

```yaml
management:
  metrics:
    export:
      elastic:
        index: metrics-${ELASTIC_ENVIRONMENT:development}
```

### Batch Configuration

Optimize batch settings for high-volume applications:

```yaml
management:
  metrics:
    export:
      elastic:
        batch-size: 5000
        step: 30s
```

## Security Best Practices

1. **Use API Keys**: Never use username/password in configuration
2. **Rotate Keys**: Regularly rotate API keys
3. **Limit Permissions**: Grant only necessary permissions
4. **Use Environment Variables**: Store credentials in `.env`, not in code
5. **Enable HTTPS**: Always use HTTPS for Elastic Cloud connections

## Additional Resources

- [Micrometer Elastic Documentation](https://micrometer.io/docs/registry/elastic)
- [Elastic Cloud Documentation](https://www.elastic.co/guide/en/cloud/current/index.html)
- [Kibana Guide](https://www.elastic.co/guide/en/kibana/current/index.html)
- [Elasticsearch API Reference](https://www.elastic.co/guide/en/elasticsearch/reference/current/index.html)

## Summary

Elastic Cloud integration provides:
- ✅ Automatic metrics export (JVM, application, HTTP)
- ✅ Real-time monitoring in Kibana
- ✅ Historical data analysis
- ✅ Custom dashboards and visualizations
- ✅ Alerting capabilities
- ✅ Scalable and managed infrastructure

Enable Elastic metrics by setting `ELASTIC_METRICS_ENABLED=true` in your `.env` file and providing valid Elastic Cloud credentials.
