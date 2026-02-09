# Unit Testing Guide

This guide explains how to run and understand the unit tests for the Dual DB Order Service.

## Test Structure

The project includes comprehensive unit tests for:
- **Controller Layer**: `OrderControllerTest`, `InventoryControllerTest`
- **Service Layer**: `OrderServiceImplTest`, `InventoryServiceImplTest`
- **Test Utilities**: `TestDataBuilder` for consistent mock data

## Running Tests

### Run All Tests
```bash
mvn test
```

### Run Specific Test Class
```bash
# Run OrderControllerTest only
mvn test -Dtest=OrderControllerTest

# Run InventoryServiceImplTest only
mvn test -Dtest=InventoryServiceImplTest
```

### Run Specific Test Method
```bash
# Run specific test method
mvn test -Dtest=OrderControllerTest#testCreateOrder
```

### Run Tests with Coverage
```bash
# Requires jacoco plugin (add to pom.xml if needed)
mvn clean test jacoco:report
```

### Run Tests in IDE
- **IntelliJ IDEA**: Right-click on test class → Run
- **Eclipse**: Right-click on test class → Run As → JUnit Test
- **VS Code**: Use Java Test Runner extension

## Test Commands Summary

| Command | Description |
|---------|-------------|
| `mvn test` | Run all tests |
| `mvn clean test` | Clean and run all tests |
| `mvn test -Dtest=ClassName` | Run specific test class |
| `mvn test -Dtest=ClassName#methodName` | Run specific test method |
| `mvn test -DfailIfNoTests=false` | Run tests even if no tests found |
| `mvn test -Dmaven.test.skip=false` | Force test execution |

## Test Coverage

### Controller Tests (`OrderControllerTest`, `InventoryControllerTest`)

**What's Tested:**
- ✅ HTTP request/response handling
- ✅ Status codes (200, 201, 400, 404, etc.)
- ✅ JSON request/response validation
- ✅ Path variables and query parameters
- ✅ Error handling

**Example Test:**
```java
@Test
@DisplayName("Should create a new order")
void testCreateOrder() throws Exception {
    when(orderService.createOrder(any(OrderDTO.class))).thenReturn(orderDTO);
    
    mockMvc.perform(post("/api/orders")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(orderDTO)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").value(1L))
            .andExpect(jsonPath("$.orderNumber").value("ORD-000001"));
    
    verify(orderService, times(1)).createOrder(any(OrderDTO.class));
}
```

### Service Tests (`OrderServiceImplTest`, `InventoryServiceImplTest`)

**What's Tested:**
- ✅ Business logic
- ✅ Repository interactions
- ✅ Data transformations
- ✅ Exception handling
- ✅ Edge cases (not found, duplicates, etc.)

**Example Test:**
```java
@Test
void testCreateOrder() {
    when(inventoryService.getInventoryByProductId("PROD-001")).thenReturn(inventoryDTO);
    when(orderMapper.toEntity(any(OrderDTO.class))).thenReturn(orderEntity);
    when(orderRepository.save(any(OrderEntity.class))).thenReturn(orderEntity);
    when(orderMapper.toDTO(any(OrderEntity.class))).thenReturn(orderDTO);
    
    OrderDTO result = orderService.createOrder(orderDTO);
    
    assertNotNull(result);
    verify(inventoryService, times(1)).getInventoryByProductId("PROD-001");
    verify(orderRepository, times(1)).save(any(OrderEntity.class));
}
```

## Test Data Builder

The `TestDataBuilder` utility class provides consistent mock data:

```java
// Create OrderDTO
OrderDTO orderDTO = TestDataBuilder.createOrderDTO(1L);

// Create InventoryDTO
InventoryDTO inventoryDTO = TestDataBuilder.createInventoryDTO("PROD-001");

// Create lists
List<OrderDTO> orders = TestDataBuilder.createOrderDTOList(3);
```

**Benefits:**
- Consistent test data across all tests
- Easy to maintain and update
- Reduces code duplication

## Test Annotations

| Annotation | Purpose |
|------------|---------|
| `@Test` | Marks a method as a test |
| `@DisplayName` | Provides a readable test name |
| `@BeforeEach` | Runs before each test method |
| `@Mock` | Creates a mock object |
| `@MockBean` | Creates a Spring mock bean |
| `@InjectMocks` | Injects mocks into the test class |
| `@WebMvcTest` | Tests only the web layer |
| `@ExtendWith(MockitoExtension.class)` | Enables Mockito for JUnit 5 |

## Mocking with Mockito

### Basic Mocking
```java
@Mock
private OrderRepository orderRepository;

@Mock
private OrderService orderService;

@InjectMocks
private OrderServiceImpl orderService;
```

### Stubbing Behavior
```java
// Return value when method is called
when(orderService.getOrderById(1L)).thenReturn(orderDTO);

// Throw exception
when(orderService.getOrderById(999L))
    .thenThrow(new RuntimeException("Order not found"));

// Do nothing for void methods
doNothing().when(orderService).deleteOrder(1L);
```

### Verification
```java
// Verify method was called
verify(orderService, times(1)).getOrderById(1L);

// Verify method was never called
verify(orderService, never()).deleteOrder(any());

// Verify method was called with specific argument
verify(orderService).createOrder(orderDTO);
```

## Common Test Patterns

### Testing Success Cases
```java
@Test
void testGetOrderById() {
    when(orderService.getOrderById(1L)).thenReturn(orderDTO);
    
    OrderDTO result = orderService.getOrderById(1L);
    
    assertNotNull(result);
    assertEquals(1L, result.getId());
    verify(orderService, times(1)).getOrderById(1L);
}
```

### Testing Exception Cases
```java
@Test
void testGetOrderByIdNotFound() {
    when(orderService.getOrderById(999L))
        .thenThrow(new RuntimeException("Order not found"));
    
    assertThrows(RuntimeException.class, 
        () -> orderService.getOrderById(999L));
}
```

### Testing HTTP Endpoints
```java
@Test
void testCreateOrder() throws Exception {
    when(orderService.createOrder(any(OrderDTO.class))).thenReturn(orderDTO);
    
    mockMvc.perform(post("/api/orders")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(orderDTO)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").value(1L));
}
```

## Troubleshooting Tests

### Issue: Tests Fail with "Repository is not available"

**Solution:** Ensure repositories are injected in `@BeforeEach`:
```java
@BeforeEach
void setUp() {
    ReflectionTestUtils.setField(service, "orderRepository", orderRepository);
    ReflectionTestUtils.setField(service, "orderMongoRepository", null);
}
```

### Issue: Mockito UnnecessaryStubbingException

**Solution:** Remove unused stubbings or use `lenient()`:
```java
lenient().when(repository.findById(any())).thenReturn(Optional.empty());
```

### Issue: Tests Pass Individually but Fail Together

**Solution:** Ensure proper cleanup in `@BeforeEach` and `@AfterEach`:
```java
@AfterEach
void tearDown() {
    reset(orderService, inventoryService);
}
```

## Best Practices

1. **Use descriptive test names**: `testCreateOrderWithValidData()`
2. **One assertion per test** (when possible)
3. **Use `@DisplayName`** for readable test output
4. **Mock external dependencies**: Database, external services
5. **Test edge cases**: Null values, empty lists, invalid input
6. **Verify interactions**: Ensure methods are called correctly
7. **Use TestDataBuilder**: For consistent test data
8. **Keep tests independent**: Each test should run in isolation

## Test Execution Output

When tests run successfully:
```
[INFO] Tests run: 25, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

When tests fail:
```
[ERROR] Tests run: 25, Failures: 2, Errors: 1, Skipped: 0
[ERROR] BUILD FAILURE
```

## Code Coverage Reports (JaCoCo)

Generate code coverage report:

```bash
# Run tests and generate coverage report
mvn clean test jacoco:report
```

**Coverage Report Location:**
- HTML Report: `target/site/jacoco/index.html`
- CSV Report: `target/site/jacoco/jacoco.csv`
- XML Report: `target/site/jacoco/jacoco.xml`

**View Coverage Report:**

**Windows:**
```powershell
start target\site\jacoco\index.html
```

**Linux/Mac:**
```bash
open target/site/jacoco/index.html
# or
xdg-open target/site/jacoco/index.html
```

**Coverage Report Features:**
- **Line Coverage**: Percentage of lines executed
- **Branch Coverage**: Percentage of branches covered
- **Method Coverage**: Percentage of methods called
- **Class Coverage**: Percentage of classes tested
- **Package Coverage**: Overall package-level coverage
- **Visual Indicators**: Green (covered), yellow (partially covered), red (not covered)
- **Source Code View**: Click on any class to see line-by-line coverage

**Coverage Thresholds:**
The JaCoCo plugin is configured with a minimum coverage threshold of 50% for packages. This ensures code quality standards.

See [Test Report Guide](TEST_REPORT_GUIDE.md) for more details.

## Continuous Integration

For CI/CD pipelines, use:
```bash
mvn clean test
```

This ensures:
- Clean build before testing
- All tests are executed
- Build fails if any test fails
- Test reports are generated in `target/surefire-reports/`

**With Coverage:**
```bash
mvn clean test jacoco:report
```

This generates both test reports and coverage reports for CI/CD integration.
