# Performance Engineering Guide: Java Profiling and Monitoring

A comprehensive guide for Performance Engineers on using Spring Boot Actuator endpoints and Java profiling tools to monitor, measure, and prevent performance bottlenecks in production applications.

## Table of Contents

1. [Introduction](#introduction)
2. [Performance Monitoring Strategy](#performance-monitoring-strategy)
3. [Actuator Endpoints for Performance](#actuator-endpoints-for-performance)
4. [Performance Metrics and Thresholds](#performance-metrics-and-thresholds)
5. [Bottleneck Identification](#bottleneck-identification)
6. [Performance Troubleshooting Workflows](#performance-troubleshooting-workflows)
7. [Alerting and SLOs](#alerting-and-slos)
8. [Performance Testing Integration](#performance-testing-integration)
9. [Best Practices](#best-practices)
10. [Case Studies](#case-studies)

---

## Introduction

### What is Performance Engineering?

Performance Engineering is the practice of designing, building, and maintaining systems that meet performance requirements while preventing bottlenecks, ensuring scalability, and maintaining optimal resource utilization.

### Key Objectives

1. **Prevent Downtime**: Identify issues before they cause system failures
2. **Optimize Resource Usage**: Ensure efficient CPU, memory, and I/O utilization
3. **Maintain SLA Compliance**: Meet response time and throughput requirements
4. **Scale Proactively**: Identify scaling needs before capacity limits are reached
5. **Cost Optimization**: Right-size infrastructure based on actual usage

### Performance Engineering vs. Performance Testing

| Aspect | Performance Testing | Performance Engineering |
|--------|-------------------|----------------------|
| **Focus** | Finding issues | Preventing issues |
| **Timing** | Before release | Continuous |
| **Scope** | Specific scenarios | Entire system |
| **Tools** | Load testing tools | Monitoring & profiling |
| **Goal** | Validate performance | Optimize continuously |

---

## Performance Monitoring Strategy

### The Three Pillars of Performance Monitoring

1. **Metrics** - Quantitative measurements over time
2. **Logs** - Event records with context
3. **Traces** - Request flow through distributed systems

### Monitoring Layers

```
┌─────────────────────────────────────┐
│  Application Layer                 │
│  - Business metrics                │
│  - Custom performance counters     │
└─────────────────────────────────────┘
           ↓
┌─────────────────────────────────────┐
│  Runtime Layer                      │
│  - JVM metrics (memory, GC, threads)│
│  - Application metrics              │
└─────────────────────────────────────┘
           ↓
┌─────────────────────────────────────┐
│  Infrastructure Layer               │
│  - CPU, Memory, Disk, Network      │
│  - Container/VM metrics             │
└─────────────────────────────────────┘
```

### Performance Monitoring Maturity Model

**Level 1: Reactive**
- Monitor basic health
- React to incidents
- Manual investigation

**Level 2: Proactive**
- Set up alerts
- Define thresholds
- Automated dashboards

**Level 3: Predictive**
- Trend analysis
- Capacity planning
- Anomaly detection

**Level 4: Autonomous**
- Auto-scaling
- Self-healing
- ML-based optimization

---

## Actuator Endpoints for Performance

### 1. Health Endpoint (`/actuator/health`)

#### Purpose
Monitor application and dependency health status.

#### Performance Engineering Use Cases

**1. Dependency Health Monitoring**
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
        "threshold": 10485760
      }
    }
  }
}
```

**Performance Indicators:**
- **Database Health**: Connection pool exhaustion, slow queries
- **Disk Space**: Low disk can cause write failures, log rotation issues
- **Memory**: Out of memory conditions

**Alerting Thresholds:**
```yaml
Health Status:
  - UP: Normal operation
  - DOWN: Critical - immediate action required
  - OUT_OF_SERVICE: Degraded - investigate soon
  - UNKNOWN: Unknown state - check monitoring

Disk Space:
  - Warning: < 20% free
  - Critical: < 10% free
```

**Performance Impact:**
- Health checks should complete in < 100ms
- Frequent health checks (every 10-30s) can impact performance
- Use lightweight checks for frequent polling

#### Monitoring Strategy

```bash
# Continuous monitoring script
while true; do
  STATUS=$(curl -s http://localhost:8085/actuator/health | jq -r '.status')
  if [ "$STATUS" != "UP" ]; then
    echo "ALERT: Application health is $STATUS at $(date)"
    # Send alert
  fi
  sleep 30
done
```

---

### 2. Info Endpoint (`/actuator/info`)

#### Purpose
Display application information (version, build info, custom details).

#### Performance Engineering Use Cases

**1. Version Tracking**
```json
{
  "app": {
    "name": "dual-db-order-service",
    "version": "1.0.0",
    "build": {
      "time": "2026-02-08T10:00:00Z"
    }
  },
  "git": {
    "commit": {
      "id": "abc123",
      "time": "2026-02-08T09:00:00Z"
    }
  }
}
```

**Performance Impact:**
- Track performance regressions by version
- Correlate performance changes with deployments
- A/B testing performance comparisons

**Use Cases:**
- Identify performance degradation after deployment
- Compare performance across versions
- Track performance improvements

---

### 3. Metrics Endpoint (`/actuator/metrics`)

#### Purpose
Expose application and JVM metrics for performance analysis.

#### Key Performance Metrics

##### JVM Memory Metrics

**Metric: `jvm.memory.used`**
```bash
curl http://localhost:8085/actuator/metrics/jvm.memory.used
```

**Response:**
```json
{
  "name": "jvm.memory.used",
  "measurements": [
    {
      "statistic": "VALUE",
      "value": 1234567890
    }
  ],
  "availableTags": [
    {
      "tag": "area",
      "values": ["heap", "nonheap"]
    },
    {
      "tag": "id",
      "values": ["G1 Old Gen", "G1 Survivor Space", "Metaspace"]
    }
  ]
}
```

**Performance Analysis:**

1. **Heap Memory Usage**
   ```bash
   # Get heap memory usage
   curl "http://localhost:8085/actuator/metrics/jvm.memory.used?tag=area:heap"
   ```

   **Thresholds:**
   - **Normal**: < 70% of max heap
   - **Warning**: 70-85% of max heap
   - **Critical**: > 85% of max heap
   - **Danger**: > 95% of max heap (imminent OOM)

2. **Non-Heap Memory (Metaspace)**
   ```bash
   # Get metaspace usage
   curl "http://localhost:8085/actuator/metrics/jvm.memory.used?tag=id:Metaspace"
   ```

   **Thresholds:**
   - **Normal**: < 80% of max metaspace
   - **Warning**: 80-90% of max metaspace
   - **Critical**: > 90% of max metaspace

**Performance Bottleneck Indicators:**
- **Memory Leak**: Steadily increasing memory usage over time
- **Insufficient Heap**: Frequent GC, high GC pause times
- **Metaspace Issues**: Class loader leaks, excessive dynamic class generation

##### Garbage Collection Metrics

**Metric: `jvm.gc.pause`**
```bash
curl http://localhost:8085/actuator/metrics/jvm.gc.pause
```

**Performance Analysis:**

**GC Pause Time Thresholds:**
- **Young GC**: < 50ms (acceptable)
- **Full GC**: < 200ms (acceptable)
- **Critical**: > 1 second (performance degradation)

**GC Frequency Thresholds:**
- **Young GC**: < 10 per minute (normal)
- **Full GC**: < 1 per hour (normal)
- **Warning**: Full GC > 1 per 10 minutes
- **Critical**: Full GC > 1 per minute

**Bottleneck Indicators:**
- **High GC Frequency**: Insufficient heap, memory leaks
- **Long GC Pauses**: Large heap, poor GC tuning
- **GC Thrashing**: > 50% time spent in GC

**Monitoring Script:**
```bash
# Monitor GC metrics
while true; do
  GC_PAUSE=$(curl -s "http://localhost:8085/actuator/metrics/jvm.gc.pause" | \
    jq '.measurements[] | select(.statistic=="TOTAL_TIME") | .value')
  
  if (( $(echo "$GC_PAUSE > 1000" | bc -l) )); then
    echo "ALERT: GC pause time is ${GC_PAUSE}ms at $(date)"
  fi
  sleep 60
done
```

##### Thread Metrics

**Metric: `jvm.threads.live`**
```bash
curl http://localhost:8085/actuator/metrics/jvm.threads.live
```

**Performance Analysis:**

**Thread Count Thresholds:**
- **Normal**: < 200 threads
- **Warning**: 200-500 threads
- **Critical**: > 500 threads
- **Danger**: > 1000 threads (context switching overhead)

**Thread State Monitoring:**
```bash
# Get thread dump to analyze thread states
curl http://localhost:8085/actuator/threaddump > threaddump.json
```

**Bottleneck Indicators:**
- **High Thread Count**: Thread leaks, inefficient thread pool sizing
- **Many Blocked Threads**: Lock contention, resource contention
- **Deadlocks**: Circular dependencies, improper locking

##### HTTP Request Metrics

**Metric: `http.server.requests`**
```bash
curl http://localhost:8085/actuator/metrics/http.server.requests
```

**Performance Analysis:**

**Response Time Thresholds (p95):**
- **Excellent**: < 100ms
- **Good**: 100-500ms
- **Acceptable**: 500ms-1s
- **Warning**: 1-3s
- **Critical**: > 3s

**Throughput Thresholds:**
- **Requests per Second**: Monitor against expected load
- **Concurrent Requests**: Monitor against thread pool size

**Status Code Monitoring:**
```bash
# Get error rate
curl "http://localhost:8085/actuator/metrics/http.server.requests?tag=status:500"
```

**Error Rate Thresholds:**
- **Normal**: < 0.1% (1 error per 1000 requests)
- **Warning**: 0.1-1%
- **Critical**: > 1%

**Performance Dashboard Query:**
```bash
# Get p95 response time for specific endpoint
curl "http://localhost:8085/actuator/metrics/http.server.requests?tag=uri:/api/orders"
```

##### Database Connection Pool Metrics

**Metric: `hikaricp.connections.active`**
```bash
curl http://localhost:8085/actuator/metrics/hikaricp.connections.active
```

**Performance Analysis:**

**Connection Pool Thresholds:**
- **Normal**: < 70% of max pool size
- **Warning**: 70-85% of max pool size
- **Critical**: > 85% of max pool size
- **Danger**: 100% (requests waiting for connections)

**Bottleneck Indicators:**
- **High Active Connections**: Slow queries, connection leaks
- **Long Wait Times**: Insufficient pool size, slow database
- **Connection Timeouts**: Database unavailable, network issues

---

### 4. Prometheus Endpoint (`/actuator/prometheus`)

#### Purpose
Expose metrics in Prometheus format for time-series monitoring.

#### Performance Engineering Use Cases

**1. Time-Series Analysis**
```bash
curl http://localhost:8085/actuator/prometheus
```

**Sample Output:**
```
# HELP jvm_memory_used_bytes The amount of used memory
# TYPE jvm_memory_used_bytes gauge
jvm_memory_used_bytes{area="heap",id="G1 Old Gen"} 1.23456789E8

# HELP http_server_requests_seconds HTTP server request duration
# TYPE http_server_requests_seconds summary
http_server_requests_seconds_count{method="GET",uri="/api/orders",status="200"} 1234
http_server_requests_seconds_sum{method="GET",uri="/api/orders",status="200"} 45.67
```

**Performance Queries (PromQL):**

**1. Average Response Time (last 5 minutes)**
```promql
rate(http_server_requests_seconds_sum[5m]) / rate(http_server_requests_seconds_count[5m])
```

**2. Error Rate (last 5 minutes)**
```promql
rate(http_server_requests_seconds_count{status=~"5.."}[5m]) / 
rate(http_server_requests_seconds_count[5m])
```

**3. Memory Usage Percentage**
```promql
jvm_memory_used_bytes{area="heap"} / jvm_memory_max_bytes{area="heap"} * 100
```

**4. GC Pause Time (last hour)**
```promql
rate(jvm_gc_pause_seconds_sum[1h])
```

**5. Active Database Connections**
```promql
hikaricp_connections_active / hikaricp_connections_max * 100
```

**6. Request Throughput**
```promql
rate(http_server_requests_seconds_count[5m])
```

#### Prometheus Alerting Rules

**Example `alerts.yml`:**
```yaml
groups:
  - name: application_performance
    interval: 30s
    rules:
      # High response time
      - alert: HighResponseTime
        expr: |
          rate(http_server_requests_seconds_sum[5m]) / 
          rate(http_server_requests_seconds_count[5m]) > 1
        for: 5m
        labels:
          severity: warning
        annotations:
          summary: "High response time detected"
          description: "Average response time is {{ $value }}s"

      # High error rate
      - alert: HighErrorRate
        expr: |
          rate(http_server_requests_seconds_count{status=~"5.."}[5m]) / 
          rate(http_server_requests_seconds_count[5m]) > 0.01
        for: 2m
        labels:
          severity: critical
        annotations:
          summary: "High error rate detected"
          description: "Error rate is {{ $value | humanizePercentage }}"

      # High memory usage
      - alert: HighMemoryUsage
        expr: |
          jvm_memory_used_bytes{area="heap"} / 
          jvm_memory_max_bytes{area="heap"} > 0.85
        for: 5m
        labels:
          severity: warning
        annotations:
          summary: "High memory usage"
          description: "Memory usage is {{ $value | humanizePercentage }}"

      # GC pause time
      - alert: LongGCPause
        expr: |
          rate(jvm_gc_pause_seconds_sum[5m]) > 1
        for: 5m
        labels:
          severity: warning
        annotations:
          summary: "Long GC pause detected"
          description: "GC pause time is {{ $value }}s"

      # Database connection pool exhaustion
      - alert: DatabasePoolExhausted
        expr: |
          hikaricp_connections_active / hikaricp_connections_max > 0.85
        for: 2m
        labels:
          severity: critical
        annotations:
          summary: "Database connection pool nearly exhausted"
          description: "{{ $value | humanizePercentage }} of connections in use"
```

---

### 5. HTTP Trace Endpoint (`/actuator/httptrace`)

#### Purpose
Track HTTP request/response details for performance analysis.

#### Performance Engineering Use Cases

**1. Request Flow Analysis**
```bash
curl http://localhost:8085/actuator/httptrace
```

**Response:**
```json
{
  "traces": [
    {
      "timestamp": "2026-02-08T22:00:00.000Z",
      "request": {
        "method": "GET",
        "uri": "/api/orders/123",
        "headers": {
          "accept": ["application/json"],
          "user-agent": ["PostmanRuntime/7.29.0"]
        },
        "remoteAddress": "127.0.0.1"
      },
      "response": {
        "status": 200,
        "headers": {
          "Content-Type": ["application/json"]
        }
      },
      "timeTaken": 234
    }
  ]
}
```

**Performance Analysis:**

**1. Identify Slow Endpoints**
```bash
# Extract slow requests (> 1 second)
curl -s http://localhost:8085/actuator/httptrace | \
  jq '.traces[] | select(.timeTaken > 1000)'
```

**2. Analyze Response Time Distribution**
```bash
# Calculate statistics
curl -s http://localhost:8085/actuator/httptrace | \
  jq '[.traces[].timeTaken] | 
      {min: min, max: max, avg: (add/length), 
       p50: sort | .[length/2], 
       p95: sort | .[length*95/100], 
       p99: sort | .[length*99/100]}'
```

**3. Error Analysis**
```bash
# Find failed requests
curl -s http://localhost:8085/actuator/httptrace | \
  jq '.traces[] | select(.response.status >= 400)'
```

**Performance Bottleneck Identification:**

- **Slow URI Patterns**: Identify endpoints needing optimization
- **High Error Rates**: Identify problematic endpoints
- **Request Patterns**: Understand traffic distribution
- **Response Time Trends**: Track performance degradation

**Limitations:**
- Limited trace history (last 100 requests by default)
- Memory overhead for high-traffic applications
- Not suitable for production monitoring (use distributed tracing instead)

---

### 6. Thread Dump Endpoint (`/actuator/threaddump`)

#### Purpose
Capture current thread state for deadlock detection and performance analysis.

#### Performance Engineering Use Cases

**1. Deadlock Detection**
```bash
curl http://localhost:8085/actuator/threaddump > threaddump.json
```

**Analyze with jstack or online tools:**
```bash
# Find deadlocks
jstack <PID> | grep -A 10 "deadlock"
```

**2. Thread State Analysis**
```bash
# Count threads by state
curl -s http://localhost:8085/actuator/threaddump | \
  jq '[.threads[].threadState] | group_by(.) | 
      map({state: .[0], count: length})'
```

**Thread State Thresholds:**
- **RUNNABLE**: Normal (should be majority)
- **BLOCKED**: Lock contention (investigate if > 10%)
- **WAITING**: Waiting for resources (investigate if > 20%)
- **TIMED_WAITING**: Timeout-based waiting (normal)

**3. Lock Contention Analysis**
```bash
# Find threads waiting on locks
curl -s http://localhost:8085/actuator/threaddump | \
  jq '.threads[] | select(.threadState == "BLOCKED") | 
      {name: .threadName, lock: .lockName}'
```

**Performance Bottleneck Indicators:**

**1. High Blocked Threads**
- **Symptom**: Many threads in BLOCKED state
- **Cause**: Lock contention, synchronized blocks
- **Impact**: Reduced throughput, increased latency
- **Solution**: Reduce lock scope, use concurrent collections

**2. Thread Leaks**
- **Symptom**: Continuously increasing thread count
- **Cause**: Threads not being released, executor not shutting down
- **Impact**: Memory exhaustion, context switching overhead
- **Solution**: Proper thread pool management, executor shutdown

**3. Deadlocks**
- **Symptom**: Application hangs, no progress
- **Cause**: Circular lock dependencies
- **Impact**: Complete application freeze
- **Solution**: Lock ordering, avoid nested locks

**Thread Dump Analysis Workflow:**

```bash
#!/bin/bash
# Performance analysis script

# 1. Capture thread dump
curl -s http://localhost:8085/actuator/threaddump > threaddump_$(date +%Y%m%d_%H%M%S).json

# 2. Analyze thread states
echo "=== Thread State Distribution ==="
curl -s http://localhost:8085/actuator/threaddump | \
  jq '[.threads[].threadState] | group_by(.) | 
      map({state: .[0], count: length}) | sort_by(.count) | reverse'

# 3. Find blocked threads
echo -e "\n=== Blocked Threads ==="
curl -s http://localhost:8085/actuator/threaddump | \
  jq '.threads[] | select(.threadState == "BLOCKED") | 
      {name: .threadName, lock: .lockName}'

# 4. Check for deadlocks
echo -e "\n=== Deadlock Check ==="
curl -s http://localhost:8085/actuator/threaddump | \
  jq '.threads[] | select(.threadState == "BLOCKED") | 
      .threadName' | wc -l
```

---

### 7. Heap Dump Endpoint (`/actuator/heapdump`)

#### Purpose
Capture JVM heap memory snapshot for memory leak analysis.

#### Performance Engineering Use Cases

**1. Memory Leak Detection**
```bash
curl http://localhost:8085/actuator/heapdump -o heapdump.hprof
```

**Analyze with Eclipse MAT (Memory Analyzer Tool):**
1. Open heap dump in MAT
2. Run "Leak Suspects Report"
3. Analyze object retention paths
4. Identify memory leaks

**2. Memory Usage Analysis**
```bash
# Download heap dump
curl http://localhost:8085/actuator/heapdump -o heapdump.hprof

# Analyze with jhat (Java Heap Analysis Tool)
jhat heapdump.hprof
# Open http://localhost:7000 in browser
```

**Performance Bottleneck Indicators:**

**1. Memory Leaks**
- **Symptom**: Continuously increasing memory usage
- **Pattern**: Objects not being garbage collected
- **Impact**: OutOfMemoryError, frequent GC, performance degradation
- **Analysis**: Compare heap dumps over time

**2. Large Object Retention**
- **Symptom**: Large objects consuming significant memory
- **Pattern**: Caches, collections holding references
- **Impact**: High memory usage, GC pressure
- **Analysis**: Identify largest objects in heap

**3. Class Loader Leaks**
- **Symptom**: Metaspace continuously growing
- **Pattern**: Classes not being unloaded
- **Impact**: Metaspace exhaustion
- **Analysis**: Check class loader instances

**Heap Dump Analysis Workflow:**

```bash
#!/bin/bash
# Memory analysis workflow

# 1. Capture baseline heap dump
echo "Capturing baseline heap dump..."
curl -s http://localhost:8085/actuator/heapdump -o heapdump_baseline_$(date +%Y%m%d_%H%M%S).hprof

# 2. Wait for memory growth
echo "Waiting 30 minutes for memory growth..."
sleep 1800

# 3. Capture comparison heap dump
echo "Capturing comparison heap dump..."
curl -s http://localhost:8085/actuator/heapdump -o heapdump_comparison_$(date +%Y%m%d_%H%M%S).hprof

# 4. Compare heap dumps (requires MAT or similar tool)
echo "Compare heap dumps using Eclipse MAT:"
echo "  - Open both heap dumps"
echo "  - Use 'Compare' feature"
echo "  - Identify objects that grew significantly"
```

**Best Practices:**
- Capture heap dumps during low-traffic periods
- Heap dumps are large (can be GBs) - ensure sufficient disk space
- Use compression: `curl ... | gzip > heapdump.hprof.gz`
- Analyze heap dumps on separate machines (not production)

---

## Performance Metrics and Thresholds

### Comprehensive Performance Dashboard

#### Application-Level Metrics

| Metric | Normal | Warning | Critical | Action |
|--------|--------|---------|----------|--------|
| **Response Time (p95)** | < 500ms | 500ms-1s | > 1s | Optimize code, scale |
| **Error Rate** | < 0.1% | 0.1-1% | > 1% | Investigate errors |
| **Throughput** | > Expected | 80-100% | < 80% | Scale horizontally |
| **Availability** | > 99.9% | 99-99.9% | < 99% | High priority fix |

#### JVM-Level Metrics

| Metric | Normal | Warning | Critical | Action |
|--------|--------|---------|----------|--------|
| **Heap Usage** | < 70% | 70-85% | > 85% | Increase heap, fix leaks |
| **GC Pause Time** | < 200ms | 200ms-1s | > 1s | Tune GC, reduce heap |
| **GC Frequency** | < 10/min | 10-30/min | > 30/min | Increase heap |
| **Thread Count** | < 200 | 200-500 | > 500 | Fix leaks, optimize |
| **Metaspace Usage** | < 80% | 80-90% | > 90% | Increase metaspace |

#### Infrastructure Metrics

| Metric | Normal | Warning | Critical | Action |
|--------|--------|---------|----------|--------|
| **CPU Usage** | < 70% | 70-85% | > 85% | Scale, optimize |
| **Memory Usage** | < 80% | 80-90% | > 90% | Scale, optimize |
| **Disk I/O** | < 70% | 70-85% | > 85% | Optimize I/O |
| **Network I/O** | < 70% | 70-85% | > 85% | Scale network |

### SLO (Service Level Objective) Definition

**Example SLO for Order Service:**

```yaml
SLOs:
  Availability:
    Target: 99.9% uptime
    Measurement: 30-day rolling window
    Error Budget: 43 minutes downtime per month

  Latency:
    Target: p95 < 500ms
    Measurement: All API endpoints
    Error Budget: 5% of requests can exceed

  Error Rate:
    Target: < 0.1% errors
    Measurement: 5xx status codes
    Error Budget: 1 error per 1000 requests

  Throughput:
    Target: Handle 1000 req/s
    Measurement: Peak load capacity
    Error Budget: 10% degradation acceptable
```

---

## Bottleneck Identification

### Performance Bottleneck Categories

#### 1. CPU Bottlenecks

**Symptoms:**
- High CPU usage (> 85%)
- Slow response times
- Request queuing

**Identification:**
```bash
# Monitor CPU usage
top -H -p <PID>

# Profile CPU usage with JFR
jcmd <PID> JFR.start name=cpu_profile duration=60s filename=cpu.jfr
```

**Common Causes:**
- Inefficient algorithms
- Excessive logging
- Synchronous processing
- CPU-intensive operations

**Solutions:**
- Optimize algorithms
- Reduce logging verbosity
- Use async processing
- Offload CPU-intensive tasks

#### 2. Memory Bottlenecks

**Symptoms:**
- High memory usage
- Frequent GC
- OutOfMemoryError
- Slow response times

**Identification:**
```bash
# Monitor memory
curl http://localhost:8085/actuator/metrics/jvm.memory.used

# Analyze heap dump
curl http://localhost:8085/actuator/heapdump -o heapdump.hprof
```

**Common Causes:**
- Memory leaks
- Insufficient heap
- Large object retention
- Inefficient data structures

**Solutions:**
- Fix memory leaks
- Increase heap size
- Optimize data structures
- Use object pooling

#### 3. I/O Bottlenecks

**Symptoms:**
- Slow database queries
- High disk I/O
- Network latency
- Connection pool exhaustion

**Identification:**
```bash
# Monitor database connections
curl http://localhost:8085/actuator/metrics/hikaricp.connections.active

# Monitor HTTP trace
curl http://localhost:8085/actuator/httptrace
```

**Common Causes:**
- Slow database queries
- Network latency
- Disk I/O saturation
- Connection pool too small

**Solutions:**
- Optimize queries
- Add database indexes
- Increase connection pool
- Use connection pooling
- Implement caching

#### 4. Thread Contention Bottlenecks

**Symptoms:**
- High thread count
- Many blocked threads
- Deadlocks
- Slow response times

**Identification:**
```bash
# Get thread dump
curl http://localhost:8085/actuator/threaddump > threaddump.json

# Analyze thread states
jq '.threads[] | select(.threadState == "BLOCKED")' threaddump.json
```

**Common Causes:**
- Lock contention
- Thread leaks
- Insufficient thread pool
- Synchronous blocking calls

**Solutions:**
- Reduce lock scope
- Use concurrent collections
- Fix thread leaks
- Increase thread pool size
- Use async processing

### Bottleneck Analysis Workflow

```
1. Identify Symptom
   ↓
2. Check Health Endpoint
   ↓
3. Analyze Metrics
   ├─→ CPU High? → Profile CPU
   ├─→ Memory High? → Analyze Heap
   ├─→ I/O Slow? → Check Database/Network
   └─→ Threads Blocked? → Analyze Thread Dump
   ↓
4. Identify Root Cause
   ↓
5. Implement Fix
   ↓
6. Verify Improvement
   ↓
7. Monitor Continuously
```

---

## Performance Troubleshooting Workflows

### Workflow 1: Slow Response Times

**Step 1: Identify Affected Endpoints**
```bash
curl -s http://localhost:8085/actuator/httptrace | \
  jq '.traces[] | select(.timeTaken > 1000) | 
      {uri: .request.uri, time: .timeTaken}'
```

**Step 2: Check Application Metrics**
```bash
# Check response time distribution
curl "http://localhost:8085/actuator/metrics/http.server.requests?tag=uri:/api/orders"
```

**Step 3: Check JVM Metrics**
```bash
# Check GC pause times
curl http://localhost:8085/actuator/metrics/jvm.gc.pause

# Check memory usage
curl http://localhost:8085/actuator/metrics/jvm.memory.used
```

**Step 4: Check Database Metrics**
```bash
# Check connection pool
curl http://localhost:8085/actuator/metrics/hikaricp.connections.active
```

**Step 5: Profile Application**
```bash
# Start JFR profiling
jcmd <PID> JFR.start name=slow_response duration=300s filename=slow_response.jfr
```

### Workflow 2: High Memory Usage

**Step 1: Monitor Memory Trends**
```bash
# Track memory over time
while true; do
  MEMORY=$(curl -s "http://localhost:8085/actuator/metrics/jvm.memory.used?tag=area:heap" | \
    jq '.measurements[0].value')
  echo "$(date): $MEMORY bytes"
  sleep 60
done > memory_trend.log
```

**Step 2: Capture Heap Dump**
```bash
curl http://localhost:8085/actuator/heapdump -o heapdump_$(date +%Y%m%d_%H%M%S).hprof
```

**Step 3: Analyze Heap Dump**
- Open in Eclipse MAT
- Run "Leak Suspects Report"
- Identify largest objects
- Analyze object retention paths

**Step 4: Check GC Metrics**
```bash
curl http://localhost:8085/actuator/metrics/jvm.gc.pause
```

### Workflow 3: High Error Rate

**Step 1: Identify Error Patterns**
```bash
# Get error rate
curl -s http://localhost:8085/actuator/httptrace | \
  jq '.traces[] | select(.response.status >= 400) | 
      {uri: .request.uri, status: .response.status, time: .timeTaken}'
```

**Step 2: Check Application Logs**
```bash
# Check for exceptions
grep -i "exception\|error" application.log | tail -100
```

**Step 3: Check Health Status**
```bash
curl http://localhost:8085/actuator/health
```

**Step 4: Check Dependency Health**
```bash
# Check database health
curl http://localhost:8085/actuator/health | jq '.components.db'
```

### Workflow 4: Application Hanging

**Step 1: Capture Thread Dump**
```bash
curl http://localhost:8085/actuator/threaddump > threaddump_$(date +%Y%m%d_%H%M%S).json
```

**Step 2: Analyze Thread States**
```bash
# Check for deadlocks
jq '.threads[] | select(.threadState == "BLOCKED")' threaddump.json

# Count threads by state
jq '[.threads[].threadState] | group_by(.) | map({state: .[0], count: length})' threaddump.json
```

**Step 3: Identify Blocked Threads**
```bash
# Find threads waiting on locks
jq '.threads[] | select(.threadState == "BLOCKED") | 
    {name: .threadName, lock: .lockName, stack: .stackTrace[0:3]}' threaddump.json
```

---

## Alerting and SLOs

### Alerting Strategy

**Alert Severity Levels:**

1. **Critical** - Immediate action required
   - Application down
   - Error rate > 5%
   - Response time > 5s
   - Memory > 95%

2. **Warning** - Investigate soon
   - Error rate > 1%
   - Response time > 1s
   - Memory > 85%
   - CPU > 85%

3. **Info** - Monitor trends
   - Performance degradation
   - Capacity approaching limits
   - Unusual patterns

### Alerting Rules (Prometheus)

```yaml
groups:
  - name: critical_alerts
    rules:
      - alert: ApplicationDown
        expr: up{job="order-service"} == 0
        for: 1m
        severity: critical
        
      - alert: HighErrorRate
        expr: |
          rate(http_server_requests_seconds_count{status=~"5.."}[5m]) / 
          rate(http_server_requests_seconds_count[5m]) > 0.05
        for: 2m
        severity: critical
        
      - alert: OutOfMemory
        expr: |
          jvm_memory_used_bytes{area="heap"} / 
          jvm_memory_max_bytes{area="heap"} > 0.95
        for: 1m
        severity: critical

  - name: warning_alerts
    rules:
      - alert: HighResponseTime
        expr: |
          histogram_quantile(0.95, 
            rate(http_server_requests_seconds_bucket[5m])) > 1
        for: 5m
        severity: warning
        
      - alert: HighMemoryUsage
        expr: |
          jvm_memory_used_bytes{area="heap"} / 
          jvm_memory_max_bytes{area="heap"} > 0.85
        for: 5m
        severity: warning
```

### Performance Dashboard (Grafana)

**Key Panels:**

1. **Response Time Trends**
   - p50, p95, p99 response times
   - Time range: Last 24 hours

2. **Error Rate**
   - 4xx and 5xx error rates
   - Error rate percentage

3. **Throughput**
   - Requests per second
   - Requests per minute

4. **JVM Metrics**
   - Heap memory usage
   - GC pause times
   - Thread count

5. **Database Metrics**
   - Active connections
   - Connection pool usage
   - Query response times

---

## Performance Testing Integration

### Integrating Actuator with Load Testing

**1. Baseline Metrics Collection**
```bash
# Before load test
curl http://localhost:8085/actuator/metrics > metrics_before.json

# Run load test
# ... (JMeter, Gatling, etc.)

# After load test
curl http://localhost:8085/actuator/metrics > metrics_after.json

# Compare metrics
diff metrics_before.json metrics_after.json
```

**2. Real-Time Monitoring During Load Test**
```bash
# Monitor metrics during load test
while true; do
  echo "=== $(date) ==="
  curl -s http://localhost:8085/actuator/metrics/jvm.memory.used | \
    jq '.measurements[0].value'
  curl -s http://localhost:8085/actuator/metrics/http.server.requests | \
    jq '.measurements[] | select(.statistic=="COUNT") | .value'
  sleep 10
done
```

**3. Performance Regression Detection**
```bash
# Compare performance metrics
BASELINE_P95=500  # milliseconds
CURRENT_P95=$(curl -s "http://localhost:8085/actuator/metrics/http.server.requests" | \
  jq '.measurements[] | select(.statistic=="TOTAL_TIME") | .value')

if (( $(echo "$CURRENT_P95 > $BASELINE_P95 * 1.2" | bc -l) )); then
  echo "ALERT: Performance regression detected"
  echo "Baseline: ${BASELINE_P95}ms, Current: ${CURRENT_P95}ms"
fi
```

---

## Best Practices

### 1. Monitoring Best Practices

- **Monitor Continuously**: Set up 24/7 monitoring
- **Set Appropriate Thresholds**: Based on SLOs and historical data
- **Use Multiple Metrics**: Don't rely on a single metric
- **Monitor Trends**: Look for gradual degradation
- **Alert on Anomalies**: Use anomaly detection

### 2. Performance Testing Best Practices

- **Establish Baselines**: Know normal performance
- **Test Under Load**: Simulate production load
- **Monitor During Tests**: Use Actuator endpoints
- **Compare Versions**: Track performance changes
- **Automate Testing**: Integrate into CI/CD

### 3. Troubleshooting Best Practices

- **Start with Health**: Check `/actuator/health` first
- **Use Metrics**: Quantify the problem
- **Capture Snapshots**: Thread dumps, heap dumps
- **Document Findings**: Keep troubleshooting logs
- **Verify Fixes**: Measure improvement

### 4. Production Best Practices

- **Minimal Overhead**: Actuator has low overhead
- **Secure Endpoints**: Use authentication for sensitive endpoints
- **Limit Exposure**: Don't expose all endpoints publicly
- **Monitor Monitoring**: Ensure monitoring itself doesn't fail
- **Regular Reviews**: Review metrics and alerts regularly

---

## Case Studies

### Case Study 1: Memory Leak Detection

**Problem**: Application memory usage continuously increasing, causing OOM errors.

**Investigation:**
1. Monitored memory metrics: `jvm.memory.used` showing steady increase
2. Captured heap dumps at different times
3. Compared heap dumps using Eclipse MAT

**Root Cause**: Unclosed database connections in a connection pool.

**Solution**: Fixed connection leak, added connection pool monitoring.

**Prevention**: Set up alert for `hikaricp.connections.active > 85%`.

### Case Study 2: Slow Response Times

**Problem**: API response times degraded from 200ms to 2s.

**Investigation:**
1. Analyzed HTTP trace: Identified slow endpoints
2. Checked GC metrics: High GC pause times
3. Profiled with JFR: Identified CPU-intensive operations

**Root Cause**: Inefficient algorithm in order processing.

**Solution**: Optimized algorithm, reduced complexity from O(n²) to O(n log n).

**Prevention**: Set up alert for `http.server.requests p95 > 1s`.

### Case Study 3: Thread Contention

**Problem**: Application hanging, no response to requests.

**Investigation:**
1. Captured thread dump: Found many blocked threads
2. Analyzed thread states: Identified lock contention
3. Traced lock dependencies: Found circular lock dependency

**Root Cause**: Deadlock in order processing logic.

**Solution**: Refactored locking strategy, eliminated circular dependencies.

**Prevention**: Set up alert for `threads_blocked > 10%`.

---

## Summary

### Key Takeaways

1. **Monitor Continuously**: Use Actuator endpoints for 24/7 monitoring
2. **Set Thresholds**: Define clear performance thresholds based on SLOs
3. **Alert Proactively**: Set up alerts before issues become critical
4. **Analyze Systematically**: Follow structured troubleshooting workflows
5. **Measure Improvements**: Quantify performance improvements

### Performance Engineering Checklist

- [ ] Health endpoint monitored
- [ ] Key metrics tracked (response time, error rate, throughput)
- [ ] JVM metrics monitored (memory, GC, threads)
- [ ] Database metrics tracked (connections, query times)
- [ ] Alerts configured with appropriate thresholds
- [ ] Dashboards created for visualization
- [ ] Performance baselines established
- [ ] Load testing integrated
- [ ] Troubleshooting workflows documented
- [ ] Regular performance reviews scheduled

### Next Steps

1. Set up Prometheus and Grafana for visualization
2. Configure alerting rules
3. Create performance dashboards
4. Establish performance baselines
5. Integrate with CI/CD pipeline
6. Schedule regular performance reviews

---

## Additional Resources

- [Spring Boot Actuator Documentation](https://docs.spring.io/spring-boot/docs/current/reference/html/actuator.html)
- [Micrometer Documentation](https://micrometer.io/docs)
- [Prometheus Best Practices](https://prometheus.io/docs/practices/)
- [Java Performance Tuning Guide](https://docs.oracle.com/en/java/javase/17/gctuning/)
- [Eclipse MAT Documentation](https://www.eclipse.org/mat/documentation/)

---

**Remember**: Performance engineering is an ongoing process. Continuously monitor, measure, and optimize to keep your application performing at its best.
