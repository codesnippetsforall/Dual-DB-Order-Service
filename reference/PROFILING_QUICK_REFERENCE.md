# Profiling Quick Reference

Quick reference card for common profiling and performance monitoring commands.

## Spring Boot Actuator Endpoints

```bash
# Base URL
http://localhost:8085/actuator

# Health check
curl http://localhost:8085/actuator/health

# List all metrics
curl http://localhost:8085/actuator/metrics

# Get specific metric
curl http://localhost:8085/actuator/metrics/jvm.memory.used
curl http://localhost:8085/actuator/metrics/http.server.requests
curl http://localhost:8085/actuator/metrics/jvm.gc.pause

# Prometheus metrics
curl http://localhost:8085/actuator/prometheus

# Thread dump
curl http://localhost:8085/actuator/threaddump > threaddump.txt

# Heap dump (large file)
curl http://localhost:8085/actuator/heapdump -o heapdump.hprof

# HTTP trace
curl http://localhost:8085/actuator/httptrace
```

## Java Flight Recorder (JFR)

```bash
# Find Java process ID
jps -l

# Start recording (60 seconds)
jcmd <PID> JFR.start name=recording duration=60s filename=recording.jfr

# Start continuous recording
jcmd <PID> JFR.start name=continuous filename=continuous.jfr

# Stop recording
jcmd <PID> JFR.stop name=recording

# Dump recording
jcmd <PID> JFR.dump name=recording filename=recording.jfr

# View recording with JDK Mission Control
# Download from: https://adoptium.net/jmc/
```

## VisualVM

```bash
# Start VisualVM (included with JDK)
jvisualvm

# Or download standalone
# https://visualvm.github.io/
```

**Steps:**
1. Start your application
2. Open VisualVM
3. Double-click your process
4. Go to **Profiler** tab
5. Click **CPU** or **Memory** to start profiling

## Thread and Heap Dumps

```bash
# Thread dump via jstack
jstack <PID> > threaddump.txt

# Thread dump via Actuator
curl http://localhost:8085/actuator/threaddump > threaddump.txt

# Heap dump via jmap
jmap -dump:format=b,file=heapdump.hprof <PID>

# Heap dump via Actuator
curl http://localhost:8085/actuator/heapdump -o heapdump.hprof

# Analyze heap dump
# Use Eclipse Memory Analyzer (MAT) or VisualVM
```

## Performance Testing

### Apache Bench (ab)
```bash
# Basic load test
ab -n 1000 -c 10 http://localhost:8085/api/orders

# POST request with JSON
ab -n 1000 -c 10 -p order.json -T application/json \
   http://localhost:8085/api/orders
```

### Simple Load Test Script
```bash
# Bash script
for i in {1..100}; do
  curl -X POST http://localhost:8085/api/orders \
    -H "Content-Type: application/json" \
    -d @order.json &
done
wait
```

### PowerShell Load Test
```powershell
# PowerShell script
1..100 | ForEach-Object -Parallel {
    Invoke-RestMethod -Uri "http://localhost:8085/api/orders" `
        -Method POST `
        -ContentType "application/json" `
        -Body (Get-Content order.json -Raw)
} -ThrottleLimit 10
```

## Key Metrics to Monitor

### JVM Metrics
- `jvm.memory.used` - Memory usage
- `jvm.memory.max` - Max memory
- `jvm.gc.pause` - GC pause time
- `jvm.threads.live` - Active threads
- `jvm.classes.loaded` - Loaded classes

### Application Metrics
- `http.server.requests` - HTTP request metrics
- `process.cpu.usage` - CPU usage
- `process.uptime` - Application uptime

### Database Metrics (if using HikariCP)
- `hikaricp.connections.active` - Active connections
- `hikaricp.connections.idle` - Idle connections
- `hikaricp.connections.pending` - Pending connections

## Common Performance Issues

| Issue | Symptom | Tool to Use |
|-------|---------|-------------|
| High CPU | Slow response, high CPU usage | JFR, VisualVM CPU profiler |
| Memory Leak | Increasing memory over time | Heap dump, VisualVM memory profiler |
| Slow Queries | High response time | Database query logs, Actuator metrics |
| Thread Contention | Blocked threads | Thread dump, JFR thread events |
| GC Pressure | Frequent GC pauses | JFR GC events, GC logs |

## Quick Profiling Workflow

1. **Start Application** with Actuator enabled
2. **Run Load Test** to simulate usage
3. **Monitor Metrics** via Actuator endpoints
4. **Profile CPU/Memory** using JFR or VisualVM
5. **Analyze Results** and identify bottlenecks
6. **Optimize** hot spots
7. **Re-test** to verify improvements

## Useful JVM Arguments for Profiling

```bash
# Enable JFR
-XX:+FlightRecorder

# Enable GC logging
-Xlog:gc*:file=gc.log:time,uptime:filecount=5,filesize=10M

# Enable heap dump on OOM
-XX:+HeapDumpOnOutOfMemoryError
-XX:HeapDumpPath=./heapdump.hprof

# Increase heap size for profiling
-Xmx2g -Xms2g
```

## Tips

- **Profile under load**: Profiling idle applications shows little
- **Use low overhead tools in production**: JFR has minimal overhead
- **Focus on hot spots**: Optimize methods taking most time
- **Measure before and after**: Always compare metrics
- **Use multiple tools**: Different tools provide different insights
