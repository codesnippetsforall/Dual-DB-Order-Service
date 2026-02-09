# Spring Boot Actuator Viewing Guide

This guide explains how to view and access Spring Boot Actuator endpoints and their results.

## Table of Contents

1. [Quick Start](#quick-start)
2. [Viewing Methods](#viewing-methods)
3. [Available Endpoints](#available-endpoints)
4. [Browser Access](#browser-access)
5. [Command Line (curl)](#command-line-curl)
6. [Postman](#postman)
7. [JSON Formatting](#json-formatting)
8. [Common Use Cases](#common-use-cases)

---

## Quick Start

**Base URL**: `http://localhost:8085/actuator`

**Quick Test**: Open in browser:
```
http://localhost:8085/actuator/health
```

---

## Viewing Methods

You can view Actuator results using:
1. **Web Browser** - Easiest for quick checks
2. **curl Command** - Command line tool
3. **Postman** - API testing tool
4. **PowerShell/Command Prompt** - Windows command line
5. **JSON Viewer Browser Extensions** - For formatted JSON

---

## Available Endpoints

Your application exposes these Actuator endpoints:

| Endpoint | URL | Description | Output Format |
|----------|-----|-------------|---------------|
| **Health** | `/actuator/health` | Application health status | JSON |
| **Info** | `/actuator/info` | Application information | JSON |
| **Metrics** | `/actuator/metrics` | List all available metrics | JSON |
| **Specific Metric** | `/actuator/metrics/{name}` | Get specific metric value | JSON |
| **Prometheus** | `/actuator/prometheus` | Prometheus-compatible metrics | Text |
| **HTTP Trace** | `/actuator/httptrace` | Recent HTTP requests | JSON |
| **Thread Dump** | `/actuator/threaddump` | Current thread dump | JSON |
| **Heap Dump** | `/actuator/heapdump` | Download heap dump file | Binary |

---

## Browser Access

### Method 1: Direct Browser Access

Simply open the URL in your web browser:

**Windows:**
```
# Open in default browser
start http://localhost:8085/actuator/health

# Or copy-paste into browser address bar:
http://localhost:8085/actuator/health
```

**Linux/Mac:**
```bash
# Open in default browser
xdg-open http://localhost:8085/actuator/health
# or
open http://localhost:8085/actuator/health
```

### Method 2: Browser with JSON Formatter Extension

Install a JSON formatter extension for better readability:

**Chrome Extensions:**
- JSON Formatter
- JSON Viewer
- JSONVue

**Firefox Extensions:**
- JSONView
- JSON Lite

**After installing:**
1. Open `http://localhost:8085/actuator/health` in browser
2. JSON will be automatically formatted and colorized
3. You can expand/collapse nested objects

### Method 3: View All Endpoints

Navigate to the base actuator path to see available endpoints:

```
http://localhost:8085/actuator
```

This shows links to all exposed endpoints (if your browser supports JSON).

---

## Command Line (curl)

### Windows PowerShell

```powershell
# Health check
Invoke-RestMethod -Uri "http://localhost:8085/actuator/health" | ConvertTo-Json

# List all metrics
Invoke-RestMethod -Uri "http://localhost:8085/actuator/metrics" | ConvertTo-Json

# Get specific metric
Invoke-RestMethod -Uri "http://localhost:8085/actuator/metrics/jvm.memory.used" | ConvertTo-Json

# Save to file
Invoke-RestMethod -Uri "http://localhost:8085/actuator/health" | ConvertTo-Json | Out-File health.json
```

### Windows Command Prompt (with curl)

```cmd
# Health check
curl http://localhost:8085/actuator/health

# Save to file
curl http://localhost:8085/actuator/health > health.json

# Pretty print (if jq is installed)
curl http://localhost:8085/actuator/health | jq .
```

### Linux/Mac (curl)

```bash
# Health check
curl http://localhost:8085/actuator/health

# Pretty print JSON (requires jq)
curl http://localhost:8085/actuator/health | jq .

# Save to file
curl http://localhost:8085/actuator/health > health.json

# View formatted in terminal
curl -s http://localhost:8085/actuator/health | python -m json.tool
```

### Common curl Examples

```bash
# Health check
curl http://localhost:8085/actuator/health

# List all metrics
curl http://localhost:8085/actuator/metrics

# Get JVM memory usage
curl http://localhost:8085/actuator/metrics/jvm.memory.used

# Get HTTP request metrics
curl http://localhost:8085/actuator/metrics/http.server.requests

# Get Prometheus metrics
curl http://localhost:8085/actuator/prometheus

# Get thread dump (save to file)
curl http://localhost:8085/actuator/threaddump > threaddump.json

# Get heap dump (large file, save to file)
curl http://localhost:8085/actuator/heapdump -o heapdump.hprof

# Get HTTP trace
curl http://localhost:8085/actuator/httptrace
```

---

## Postman

### Import Actuator Collection

1. **Open Postman**
2. **Click Import**
3. **Create New Collection** named "Actuator Endpoints"
4. **Add requests** for each endpoint:

#### Health Check Request

- **Method**: GET
- **URL**: `http://localhost:8085/actuator/health`
- **Headers**: None required

#### Metrics List Request

- **Method**: GET
- **URL**: `http://localhost:8085/actuator/metrics`

#### Specific Metric Request

- **Method**: GET
- **URL**: `http://localhost:8085/actuator/metrics/jvm.memory.used`
- **Note**: Replace `jvm.memory.used` with any metric name

#### Prometheus Metrics Request

- **Method**: GET
- **URL**: `http://localhost:8085/actuator/prometheus`

### Postman Environment Variables

Create an environment with:
- `baseUrl`: `http://localhost:8085`
- `actuatorBase`: `{{baseUrl}}/actuator`

Then use: `{{actuatorBase}}/health`

---

## JSON Formatting

### Online JSON Formatters

1. **JSONLint**: https://jsonlint.com/
   - Paste JSON, click "Validate JSON"
   - Automatically formats

2. **JSON Formatter**: https://jsonformatter.org/
   - Paste JSON, click "Format"
   - Copy formatted output

3. **JSON Viewer**: https://jsonviewer.stack.hu/
   - Paste JSON, view formatted

### Command Line JSON Formatting

**Windows (PowerShell):**
```powershell
# Format JSON from file
Get-Content health.json | ConvertFrom-Json | ConvertTo-Json -Depth 10

# Format JSON from URL
(Invoke-RestMethod http://localhost:8085/actuator/health) | ConvertTo-Json -Depth 10
```

**Linux/Mac (jq):**
```bash
# Format JSON
curl -s http://localhost:8085/actuator/health | jq .

# Format and save
curl -s http://localhost:8085/actuator/health | jq . > health-formatted.json
```

**Python:**
```bash
# Format JSON
curl -s http://localhost:8085/actuator/health | python -m json.tool

# Format and save
curl -s http://localhost:8085/actuator/health | python -m json.tool > health-formatted.json
```

---

## Common Use Cases

### 1. Check Application Health

**Browser:**
```
http://localhost:8085/actuator/health
```

**Expected Response:**
```json
{
  "status": "UP",
  "components": {
    "db": {
      "status": "UP",
      "details": {
        "database": "MySQL",
        "validationQuery": "isValid()"
      }
    },
    "diskSpace": {
      "status": "UP",
      "details": {
        "total": 500000000000,
        "free": 250000000000,
        "threshold": 10485760,
        "exists": true
      }
    },
    "ping": {
      "status": "UP"
    }
  }
}
```

### 2. View All Available Metrics

**Browser:**
```
http://localhost:8085/actuator/metrics
```

**Expected Response:**
```json
{
  "names": [
    "jvm.memory.used",
    "jvm.memory.max",
    "jvm.gc.pause",
    "http.server.requests",
    "process.cpu.usage",
    ...
  ]
}
```

### 3. Get Specific Metric Value

**Browser:**
```
http://localhost:8085/actuator/metrics/jvm.memory.used
```

**Expected Response:**
```json
{
  "name": "jvm.memory.used",
  "description": "The amount of used memory",
  "baseUnit": "bytes",
  "measurements": [
    {
      "statistic": "VALUE",
      "value": 123456789
    }
  ],
  "availableTags": [
    {
      "tag": "area",
      "values": ["heap", "nonheap"]
    },
    {
      "tag": "id",
      "values": ["G1 Old Gen", "G1 Survivor Space", ...]
    }
  ]
}
```

### 4. Get Metric with Tags

**Browser:**
```
http://localhost:8085/actuator/metrics/jvm.memory.used?tag=area:heap
```

**PowerShell:**
```powershell
Invoke-RestMethod "http://localhost:8085/actuator/metrics/jvm.memory.used?tag=area:heap"
```

### 5. View Prometheus Metrics

**Browser:**
```
http://localhost:8085/actuator/prometheus
```

**Expected Response:** (Plain text format)
```
# HELP jvm_memory_used_bytes The amount of used memory
# TYPE jvm_memory_used_bytes gauge
jvm_memory_used_bytes{area="heap",id="G1 Old Gen"} 1.23456789E8
jvm_memory_used_bytes{area="heap",id="G1 Survivor Space"} 2.3456789E7
...
```

### 6. View HTTP Trace

**Browser:**
```
http://localhost:8085/actuator/httptrace
```

**Expected Response:**
```json
{
  "traces": [
    {
      "timestamp": "2026-02-08T22:00:00.000Z",
      "principal": null,
      "session": null,
      "request": {
        "method": "GET",
        "uri": "/api/orders",
        "headers": {
          "accept": ["application/json"]
        },
        "remoteAddress": "127.0.0.1"
      },
      "response": {
        "status": 200,
        "headers": {
          "Content-Type": ["application/json"]
        }
      },
      "timeTaken": 45
    }
  ]
}
```

### 7. Download Thread Dump

**PowerShell:**
```powershell
Invoke-RestMethod "http://localhost:8085/actuator/threaddump" | ConvertTo-Json -Depth 20 | Out-File threaddump.json
```

**curl:**
```bash
curl http://localhost:8085/actuator/threaddump > threaddump.json
```

### 8. Download Heap Dump

**PowerShell:**
```powershell
Invoke-WebRequest -Uri "http://localhost:8085/actuator/heapdump" -OutFile "heapdump.hprof"
```

**curl:**
```bash
curl http://localhost:8085/actuator/heapdump -o heapdump.hprof
```

**Note**: Heap dumps are large binary files. Use only when needed for memory analysis.

---

## Quick Reference Commands

### Windows PowerShell

```powershell
# Health
Invoke-RestMethod http://localhost:8085/actuator/health | ConvertTo-Json

# All metrics
Invoke-RestMethod http://localhost:8085/actuator/metrics | ConvertTo-Json

# JVM memory
Invoke-RestMethod http://localhost:8085/actuator/metrics/jvm.memory.used | ConvertTo-Json

# HTTP requests
Invoke-RestMethod http://localhost:8085/actuator/metrics/http.server.requests | ConvertTo-Json

# Prometheus
Invoke-RestMethod http://localhost:8085/actuator/prometheus

# Thread dump
Invoke-RestMethod http://localhost:8085/actuator/threaddump | ConvertTo-Json -Depth 20 | Out-File threaddump.json
```

### Linux/Mac (curl + jq)

```bash
# Health
curl -s http://localhost:8085/actuator/health | jq .

# All metrics
curl -s http://localhost:8085/actuator/metrics | jq .

# JVM memory
curl -s http://localhost:8085/actuator/metrics/jvm.memory.used | jq .

# HTTP requests
curl -s http://localhost:8085/actuator/metrics/http.server.requests | jq .

# Prometheus
curl -s http://localhost:8085/actuator/prometheus

# Thread dump
curl -s http://localhost:8085/actuator/threaddump | jq . > threaddump.json
```

---

## Browser Bookmarks

Create browser bookmarks for quick access:

1. **Health**: `http://localhost:8085/actuator/health`
2. **Metrics**: `http://localhost:8085/actuator/metrics`
3. **Prometheus**: `http://localhost:8085/actuator/prometheus`
4. **HTTP Trace**: `http://localhost:8085/actuator/httptrace`

---

## Troubleshooting

### Issue: 404 Not Found

**Cause**: Endpoint not exposed or application not running

**Solution**:
1. Check application is running: `http://localhost:8085/actuator`
2. Verify endpoint is in `management.endpoints.web.exposure.include`
3. Check base path: `management.endpoints.web.base-path`

### Issue: JSON Not Formatted in Browser

**Solution**:
1. Install JSON formatter browser extension
2. Use online JSON formatter
3. Use curl with jq or Python json.tool

### Issue: Cannot Access Endpoint

**Cause**: Firewall or network restrictions

**Solution**:
1. Check firewall allows localhost connections
2. Verify port 8085 is not blocked
3. Try `127.0.0.1` instead of `localhost`

---

## Summary

**Easiest Method**: Open in browser with JSON formatter extension
```
http://localhost:8085/actuator/health
```

**Command Line**: Use curl or PowerShell Invoke-RestMethod
```powershell
Invoke-RestMethod http://localhost:8085/actuator/health | ConvertTo-Json
```

**API Testing**: Use Postman for organized testing

**Formatting**: Use browser extensions or online JSON formatters for readability
