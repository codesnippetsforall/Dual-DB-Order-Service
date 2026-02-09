# Java Profiling and Performance Analysis Guide

This guide explains how to profile and analyze the performance of your Spring Boot application using various tools and techniques.

## Table of Contents

1. [What is Profiling?](#what-is-profiling)
2. [Why Do We Need Profiling?](#why-do-we-need-profiling)
3. [When to Use Profiling](#when-to-use-profiling)
4. [Profiling Tools Overview](#profiling-tools-overview)
5. [Spring Boot Actuator (Built-in Monitoring)](#spring-boot-actuator-built-in-monitoring)
6. [Java Flight Recorder (JFR)](#java-flight-recorder-jfr)
7. [VisualVM](#visualvm)
8. [JProfiler](#jprofiler)
9. [Performance Testing](#performance-testing)
10. [Best Practices](#best-practices)

---

## What is Profiling?

**Profiling** is the process of analyzing your application's runtime behavior to identify:
- **CPU Usage**: Which methods consume the most CPU time
- **Memory Usage**: Memory allocation patterns, memory leaks, heap usage
- **Thread Activity**: Thread contention, deadlocks, thread pool utilization
- **Method Execution Time**: Slow methods, call frequency
- **Database Query Performance**: Slow queries, connection pool usage
- **Garbage Collection**: GC frequency, pause times, memory pressure

Profiling helps you understand **where** your application spends time and **why** it might be slow.

---

## Why Do We Need Profiling?

1. **Identify Bottlenecks**: Find the slowest parts of your application
2. **Optimize Performance**: Make data-driven decisions about what to optimize
3. **Memory Leak Detection**: Find objects that aren't being garbage collected
4. **Resource Optimization**: Optimize CPU, memory, and I/O usage
5. **Capacity Planning**: Understand resource requirements under load
6. **Debugging**: Understand why certain operations are slow in production
7. **Cost Reduction**: Optimize resource usage to reduce infrastructure costs

---

## When to Use Profiling?

### Development Phase
- **During Feature Development**: Profile new features to ensure they're performant
- **Before Code Review**: Identify performance issues early
- **After Refactoring**: Verify refactoring didn't introduce performance regressions

### Testing Phase
- **Load Testing**: Profile under simulated load to find bottlenecks
- **Stress Testing**: Identify breaking points and resource limits
- **Integration Testing**: Profile end-to-end workflows

### Production Phase
- **Performance Monitoring**: Continuous monitoring of production systems
- **Troubleshooting**: When users report slowness or issues
- **Capacity Planning**: Before scaling up infrastructure
- **Optimization Cycles**: Regular performance optimization sprints

---

## Profiling Tools Overview

### Comparison Table

| Tool | Type | Cost | Best For | Ease of Use |
|------|------|------|----------|-------------|
| **Spring Boot Actuator** | Built-in | Free | Health checks, metrics, basic monitoring | ⭐⭐⭐⭐⭐ |
| **Java Flight Recorder (JFR)** | Built-in (JDK 11+) | Free | Production profiling, low overhead | ⭐⭐⭐⭐ |
| **VisualVM** | Standalone | Free | Development profiling, heap analysis | ⭐⭐⭐⭐ |
| **JProfiler** | Standalone | Paid | Advanced profiling, production-ready | ⭐⭐⭐⭐⭐ |
| **YourKit** | Standalone | Paid | Enterprise profiling, deep analysis | ⭐⭐⭐⭐⭐ |
| **JConsole** | Built-in | Free | Basic monitoring, JMX | ⭐⭐⭐ |
| **Async Profiler** | Standalone | Free | CPU profiling, low overhead | ⭐⭐⭐⭐ |

---

## Spring Boot Actuator (Built-in Monitoring)

Spring Boot Actuator provides production-ready monitoring endpoints without external tools.

### Setup

Actuator is already included in your project. To enable endpoints, add to `application.yml`:

```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus,httptrace,threaddump,heapdump
  endpoint:
    health:
      show-details: always
  metrics:
    export:
      prometheus:
        enabled: true
```

### Key Endpoints

| Endpoint | URL | Description |
|----------|-----|-------------|
| **Health** | `/actuator/health` | Application health status |
| **Metrics** | `/actuator/metrics` | List all available metrics |
| **Specific Metric** | `/actuator/metrics/{metric.name}` | Get specific metric value |
| **Prometheus** | `/actuator/prometheus` | Prometheus-compatible metrics |
| **Thread Dump** | `/actuator/threaddump` | Current thread dump |
| **Heap Dump** | `/actuator/heapdump` | Download heap dump file |
| **HTTP Trace** | `/actuator/httptrace` | Recent HTTP requests |
| **Info** | `/actuator/info` | Application information |

### Example: View Metrics

```bash
# List all metrics
curl http://localhost:8085/actuator/metrics

# Get JVM memory usage
curl http://localhost:8085/actuator/metrics/jvm.memory.used

# Get HTTP request count
curl http://localhost:8085/actuator/metrics/http.server.requests

# Get database connection pool metrics
curl http://localhost:8085/actuator/metrics/hikaricp.connections.active
```

### Custom Metrics

Add custom business metrics:

```java
@Service
public class OrderServiceImpl implements OrderService {
    
    private final MeterRegistry meterRegistry;
    private final Counter orderCounter;
    private final Timer orderProcessingTimer;
    
    public OrderServiceImpl(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
        this.orderCounter = Counter.builder("orders.created")
                .description("Total orders created")
                .register(meterRegistry);
        this.orderProcessingTimer = Timer.builder("orders.processing.time")
                .description("Order processing time")
                .register(meterRegistry);
    }
    
    @Override
    public OrderDTO createOrder(OrderDTO orderDTO) {
        return orderProcessingTimer.recordCallable(() -> {
            // Your order creation logic
            OrderDTO result = // ... create order
            orderCounter.increment();
            return result;
        });
    }
}
```

---

## Java Flight Recorder (JFR)

JFR is Oracle's low-overhead profiling tool built into the JVM (JDK 11+).

### Enable JFR at Startup

Add JVM arguments when starting your application:

```bash
java -XX:+FlightRecorder \
     -XX:StartFlightRecording=duration=60s,filename=myrecording.jfr \
     -jar target/dualdborderservice-1.0.0.jar
```

### Enable JFR via Maven

Add to `pom.xml`:

```xml
<plugin>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-maven-plugin</artifactId>
    <configuration>
        <jvmArguments>
            -XX:+FlightRecorder
            -XX:StartFlightRecording=duration=60s,filename=target/recording.jfr
        </jvmArguments>
    </configuration>
</plugin>
```

### Start Recording on Running Application

```bash
# Find Java process ID
jps -l

# Start recording (replace PID with your process ID)
jcmd <PID> JFR.start name=myrecording duration=60s filename=recording.jfr

# Stop recording
jcmd <PID> JFR.stop name=myrecording

# Dump recording
jcmd <PID> JFR.dump name=myrecording filename=recording.jfr
```

### View JFR Recording

1. **JDK Mission Control (JMC)**:
   ```bash
   # Download from: https://adoptium.net/jmc/
   # Open recording.jfr in JMC
   ```

2. **Eclipse Memory Analyzer**: Can also view JFR files

### JFR Events Captured

- **CPU**: Method profiling, CPU usage
- **Memory**: Allocations, GC events, heap usage
- **Threads**: Thread states, locks, contention
- **I/O**: File and network I/O
- **Custom Events**: Application-specific events

---

## VisualVM

VisualVM is a free, visual tool for monitoring Java applications.

### Installation

1. **Download**: Included with JDK (located in `$JAVA_HOME/bin/jvisualvm`)
2. **Or Download Standalone**: https://visualvm.github.io/

### Usage

1. **Start Your Application**:
   ```bash
   mvn spring-boot:run
   ```

2. **Start VisualVM**:
   ```bash
   jvisualvm
   ```

3. **Connect to Application**:
   - VisualVM automatically detects local Java processes
   - Double-click your application process

### Key Features

#### 1. **Overview Tab**
- Process information
- JVM arguments
- System properties

#### 2. **Monitor Tab**
- **CPU Usage**: Real-time CPU graph
- **Memory**: Heap and Metaspace usage
- **Classes**: Loaded classes count
- **Threads**: Active thread count

#### 3. **Threads Tab**
- Thread timeline visualization
- Thread states (Running, Waiting, Blocked)
- Thread dump generation
- Deadlock detection

#### 4. **Sampler Tab**
- **CPU Sampling**: Methods consuming CPU
- **Memory Sampling**: Objects allocated, heap usage by type

#### 5. **Profiler Tab**
- **CPU Profiling**: Detailed method-level CPU usage
- **Memory Profiling**: Object allocation tracking

### Profiling Example

1. Go to **Profiler** tab
2. Select **CPU** or **Memory**
3. Click **CPU** button to start profiling
4. Execute operations in your application
5. Click **Stop** to view results

**CPU Profiling Results**:
- Methods sorted by total time
- Call tree showing method hierarchy
- Hot spots (methods taking most time)

**Memory Profiling Results**:
- Objects allocated by type
- Allocation sites
- Memory leak detection

---

## JProfiler

JProfiler is a commercial, advanced profiling tool with excellent UI and low overhead.

### Features

- **CPU Profiling**: Method-level and thread-level profiling
- **Memory Profiling**: Heap walker, allocation recording
- **Thread Profiling**: Thread states, lock contention
- **Database Profiling**: SQL query analysis
- **Telemetry**: System-wide monitoring
- **Remote Profiling**: Profile production servers

### Setup

1. **Download**: https://www.ej-technologies.com/products/jprofiler/overview.html
2. **Install JProfiler Agent**: 
   - Add JVM arguments: `-agentpath:/path/to/jprofiler/bin/windows-x64/libjprofilerti.dll=port=8849`
   - Or use JProfiler GUI to configure

### Usage

1. **Start Application** with JProfiler agent
2. **Connect JProfiler GUI** to application
3. **Start Profiling Session**
4. **Execute Operations** in your application
5. **Analyze Results**

### Key Views

- **Call Tree**: Method call hierarchy with timing
- **Hot Spots**: Methods sorted by execution time
- **Allocations**: Memory allocation by class
- **Heap Walker**: Browse heap contents
- **Thread Monitor**: Thread states and locks
- **Telemetry**: System metrics over time

---

## Performance Testing

### Load Testing with Apache JMeter

1. **Install JMeter**: https://jmeter.apache.org/download_jmeter.cgi

2. **Create Test Plan**:
   - Add Thread Group (users)
   - Add HTTP Request Sampler
   - Configure endpoint: `http://localhost:8085/api/orders`
   - Set method: POST
   - Add request body (JSON)

3. **Run Test**:
   ```bash
   jmeter -n -t test-plan.jmx -l results.jtl
   ```

4. **View Results**:
   - Open `results.jtl` in JMeter GUI
   - Analyze response times, throughput, errors

### Load Testing with Gatling

1. **Add Dependency** to `pom.xml`:
   ```xml
   <dependency>
       <groupId>io.gatling</groupId>
       <artifactId>gatling-maven-plugin</artifactId>
       <version>3.9.5</version>
   </dependency>
   ```

2. **Create Simulation**:
   ```scala
   class OrderServiceSimulation extends Simulation {
     val httpProtocol = http.baseUrl("http://localhost:8085")
     
     val scn = scenario("Create Orders")
       .exec(http("create_order")
         .post("/api/orders")
         .body(StringBody("""{"customerName":"Test"}""")))
     
     setUp(scn.inject(atOnceUsers(100)))
   }
   ```

3. **Run**:
   ```bash
   mvn gatling:test
   ```

### Simple Load Test Script

```bash
# Using Apache Bench (ab)
ab -n 1000 -c 10 -p order.json -T application/json \
   http://localhost:8085/api/orders

# Using curl in loop
for i in {1..100}; do
  curl -X POST http://localhost:8085/api/orders \
    -H "Content-Type: application/json" \
    -d @order.json &
done
wait
```

---

## Performance Analysis Workflow

### Step 1: Baseline Measurement

1. **Start Application** with profiling enabled
2. **Run Load Test** to simulate realistic usage
3. **Collect Metrics**:
   - Response times
   - Throughput (requests/second)
   - Error rate
   - Resource usage (CPU, memory)

### Step 2: Identify Bottlenecks

1. **CPU Profiling**: Find methods taking most CPU time
2. **Memory Profiling**: Identify memory leaks or excessive allocations
3. **Database Profiling**: Find slow queries
4. **Thread Analysis**: Detect thread contention or deadlocks

### Step 3: Optimize

1. **Focus on Hot Spots**: Optimize methods with highest impact
2. **Database Optimization**: Add indexes, optimize queries
3. **Caching**: Cache frequently accessed data
4. **Connection Pooling**: Optimize database connection pool
5. **Async Processing**: Move long-running tasks to background

### Step 4: Verify Improvements

1. **Re-run Load Test** with same parameters
2. **Compare Metrics**: Response time, throughput, resource usage
3. **Profile Again**: Verify bottlenecks are resolved

---

## Best Practices

### 1. **Profile in Production-Like Environment**
- Use similar hardware, data volume, and load
- Production profiling with low overhead (JFR)

### 2. **Profile Under Load**
- Profiling idle applications shows little
- Simulate realistic user load

### 3. **Focus on Hot Spots**
- Don't optimize everything
- Focus on methods taking most time (80/20 rule)

### 4. **Measure Before and After**
- Always measure baseline before optimizing
- Verify optimizations actually improve performance

### 5. **Use Multiple Tools**
- Different tools provide different insights
- Combine Actuator metrics, JFR, and profilers

### 6. **Monitor Continuously**
- Set up continuous monitoring in production
- Use Actuator + Prometheus + Grafana

### 7. **Profile Database Queries**
- Enable query logging (`spring.jpa.show-sql=true`)
- Use database-specific profiling tools
- Analyze slow query logs

### 8. **Consider Overhead**
- Profiling adds overhead (5-10% typically)
- Use low-overhead tools (JFR) in production
- Use detailed profilers (JProfiler) in development

---

## Common Performance Issues and Solutions

### Issue 1: Slow Database Queries

**Symptoms**: High response times, database CPU usage

**Solution**:
- Add database indexes
- Optimize queries (avoid N+1 queries)
- Use connection pooling
- Enable query caching

### Issue 2: Memory Leaks

**Symptoms**: Increasing memory usage over time, frequent GC

**Solution**:
- Use heap dump analysis (VisualVM, Eclipse MAT)
- Identify objects not being garbage collected
- Fix references preventing GC

### Issue 3: Thread Contention

**Symptoms**: High CPU usage, slow response times, thread dumps show blocked threads

**Solution**:
- Reduce lock contention
- Use concurrent collections
- Optimize synchronized blocks
- Use thread pools appropriately

### Issue 4: Excessive Object Allocation

**Symptoms**: High GC frequency, memory pressure

**Solution**:
- Reuse objects where possible
- Use object pooling for expensive objects
- Avoid creating objects in loops
- Use primitive types instead of wrappers

---

## Quick Start Commands

### Enable Actuator Endpoints
```bash
# View health
curl http://localhost:8085/actuator/health

# View metrics
curl http://localhost:8085/actuator/metrics

# View specific metric
curl http://localhost:8085/actuator/metrics/jvm.memory.used
```

### Start JFR Recording
```bash
# Find process ID
jps -l

# Start recording
jcmd <PID> JFR.start name=recording duration=60s filename=recording.jfr

# Stop and dump
jcmd <PID> JFR.stop name=recording
jcmd <PID> JFR.dump name=recording filename=recording.jfr
```

### VisualVM
```bash
# Start VisualVM
jvisualvm

# Connect to local process automatically
```

### Generate Thread Dump
```bash
# Via Actuator
curl http://localhost:8085/actuator/threaddump > threaddump.txt

# Via jstack
jstack <PID> > threaddump.txt
```

### Generate Heap Dump
```bash
# Via Actuator
curl http://localhost:8085/actuator/heapdump -o heapdump.hprof

# Via jmap
jmap -dump:format=b,file=heapdump.hprof <PID>
```

---

## Additional Resources

- **Spring Boot Actuator**: https://docs.spring.io/spring-boot/docs/current/reference/html/actuator.html
- **Java Flight Recorder**: https://docs.oracle.com/javacomponents/jmc-5-5/jfr-runtime-guide/
- **VisualVM**: https://visualvm.github.io/
- **JProfiler**: https://www.ej-technologies.com/products/jprofiler/overview.html
- **JMeter**: https://jmeter.apache.org/
- **Gatling**: https://gatling.io/

---

## Summary

Profiling is essential for understanding and optimizing application performance. Start with **Spring Boot Actuator** for basic monitoring, use **JFR** for production profiling, and **VisualVM** or **JProfiler** for detailed analysis. Always profile under realistic load and measure before and after optimizations.
