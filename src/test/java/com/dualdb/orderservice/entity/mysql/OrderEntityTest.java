package com.dualdb.orderservice.entity.mysql;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for OrderEntity
 */
class OrderEntityTest {

    @Test
    @DisplayName("Should create OrderEntity with no-args constructor")
    void testNoArgsConstructor() {
        OrderEntity entity = new OrderEntity();
        assertNotNull(entity);
        assertNull(entity.getId());
        assertNull(entity.getOrderNumber());
    }

    @Test
    @DisplayName("Should create OrderEntity with all-args constructor")
    void testAllArgsConstructor() {
        LocalDateTime now = LocalDateTime.now();
        List<OrderEntity.OrderItem> items = new ArrayList<>();
        items.add(new OrderEntity.OrderItem("P1", "Product 1", 2, 10.0, 20.0));

        OrderEntity entity = new OrderEntity(
                1L,
                "ORD-001",
                "CUST-001",
                "John Doe",
                "john@example.com",
                100.0,
                OrderEntity.OrderStatus.PENDING,
                items,
                now,
                now
        );

        assertEquals(1L, entity.getId());
        assertEquals("ORD-001", entity.getOrderNumber());
        assertEquals("CUST-001", entity.getCustomerId());
        assertEquals("John Doe", entity.getCustomerName());
        assertEquals("john@example.com", entity.getCustomerEmail());
        assertEquals(100.0, entity.getTotalAmount());
        assertEquals(OrderEntity.OrderStatus.PENDING, entity.getStatus());
        assertNotNull(entity.getItems());
        assertEquals(1, entity.getItems().size());
        assertEquals(now, entity.getCreatedAt());
        assertEquals(now, entity.getUpdatedAt());
    }

    @Test
    @DisplayName("Should set createdAt and updatedAt on onCreate")
    void testOnCreate() {
        OrderEntity entity = new OrderEntity();
        entity.onCreate();

        assertNotNull(entity.getCreatedAt());
        assertNotNull(entity.getUpdatedAt());
        assertEquals(entity.getCreatedAt(), entity.getUpdatedAt());
    }

    @Test
    @DisplayName("Should update updatedAt on onUpdate")
    void testOnUpdate() throws InterruptedException {
        OrderEntity entity = new OrderEntity();
        entity.onCreate();
        LocalDateTime createdAt = entity.getCreatedAt();
        LocalDateTime updatedAt = entity.getUpdatedAt();

        // Wait a bit to ensure time difference
        Thread.sleep(10);

        entity.onUpdate();

        assertNotNull(entity.getUpdatedAt());
        assertEquals(createdAt, entity.getCreatedAt());
        assertTrue(entity.getUpdatedAt().isAfter(updatedAt));
    }

    @Test
    @DisplayName("Should test OrderStatus enum values")
    void testOrderStatusEnum() {
        OrderEntity.OrderStatus[] statuses = OrderEntity.OrderStatus.values();
        assertEquals(5, statuses.length);
        assertEquals(OrderEntity.OrderStatus.PENDING, OrderEntity.OrderStatus.valueOf("PENDING"));
        assertEquals(OrderEntity.OrderStatus.CONFIRMED, OrderEntity.OrderStatus.valueOf("CONFIRMED"));
        assertEquals(OrderEntity.OrderStatus.SHIPPED, OrderEntity.OrderStatus.valueOf("SHIPPED"));
        assertEquals(OrderEntity.OrderStatus.DELIVERED, OrderEntity.OrderStatus.valueOf("DELIVERED"));
        assertEquals(OrderEntity.OrderStatus.CANCELLED, OrderEntity.OrderStatus.valueOf("CANCELLED"));
    }

    @Test
    @DisplayName("Should test OrderItem nested class - no-args constructor")
    void testOrderItemNoArgsConstructor() {
        OrderEntity.OrderItem item = new OrderEntity.OrderItem();
        assertNotNull(item);
        assertNull(item.getProductId());
    }

    @Test
    @DisplayName("Should test OrderItem nested class - all-args constructor")
    void testOrderItemAllArgsConstructor() {
        OrderEntity.OrderItem item = new OrderEntity.OrderItem(
                "P1",
                "Product 1",
                2,
                10.0,
                20.0
        );

        assertEquals("P1", item.getProductId());
        assertEquals("Product 1", item.getProductName());
        assertEquals(2, item.getQuantity());
        assertEquals(10.0, item.getPrice());
        assertEquals(20.0, item.getSubtotal());
    }

    @Test
    @DisplayName("Should test setters and getters")
    void testSettersAndGetters() {
        OrderEntity entity = new OrderEntity();
        LocalDateTime now = LocalDateTime.now();

        entity.setId(2L);
        entity.setOrderNumber("ORD-002");
        entity.setCustomerId("CUST-002");
        entity.setCustomerName("Jane Doe");
        entity.setCustomerEmail("jane@example.com");
        entity.setTotalAmount(200.0);
        entity.setStatus(OrderEntity.OrderStatus.CONFIRMED);
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);

        assertEquals(2L, entity.getId());
        assertEquals("ORD-002", entity.getOrderNumber());
        assertEquals("CUST-002", entity.getCustomerId());
        assertEquals("Jane Doe", entity.getCustomerName());
        assertEquals("jane@example.com", entity.getCustomerEmail());
        assertEquals(200.0, entity.getTotalAmount());
        assertEquals(OrderEntity.OrderStatus.CONFIRMED, entity.getStatus());
        assertEquals(now, entity.getCreatedAt());
        assertEquals(now, entity.getUpdatedAt());
    }
}
