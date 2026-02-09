package com.dualdb.orderservice.entity.mongo;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for OrderDocument entity
 */
class OrderDocumentTest {

    @Test
    @DisplayName("Should create OrderDocument with no-args constructor")
    void testNoArgsConstructor() {
        OrderDocument document = new OrderDocument();
        assertNotNull(document);
        assertNull(document.getId());
        assertNull(document.getOrderNumber());
    }

    @Test
    @DisplayName("Should create OrderDocument with all-args constructor")
    void testAllArgsConstructor() {
        LocalDateTime now = LocalDateTime.now();
        List<OrderDocument.OrderItem> items = new ArrayList<>();
        items.add(new OrderDocument.OrderItem("P1", "Product 1", 2, 10.0, 20.0));

        OrderDocument document = new OrderDocument(
                "123",
                "ORD-001",
                "CUST-001",
                "John Doe",
                "john@example.com",
                100.0,
                OrderDocument.OrderStatus.PENDING,
                items,
                now,
                now
        );

        assertEquals("123", document.getId());
        assertEquals("ORD-001", document.getOrderNumber());
        assertEquals("CUST-001", document.getCustomerId());
        assertEquals("John Doe", document.getCustomerName());
        assertEquals("john@example.com", document.getCustomerEmail());
        assertEquals(100.0, document.getTotalAmount());
        assertEquals(OrderDocument.OrderStatus.PENDING, document.getStatus());
        assertNotNull(document.getItems());
        assertEquals(1, document.getItems().size());
        assertEquals(now, document.getCreatedAt());
        assertEquals(now, document.getUpdatedAt());
    }

    @Test
    @DisplayName("Should test OrderStatus enum values")
    void testOrderStatusEnum() {
        OrderDocument.OrderStatus[] statuses = OrderDocument.OrderStatus.values();
        assertEquals(5, statuses.length);
        assertEquals(OrderDocument.OrderStatus.PENDING, OrderDocument.OrderStatus.valueOf("PENDING"));
        assertEquals(OrderDocument.OrderStatus.CONFIRMED, OrderDocument.OrderStatus.valueOf("CONFIRMED"));
        assertEquals(OrderDocument.OrderStatus.SHIPPED, OrderDocument.OrderStatus.valueOf("SHIPPED"));
        assertEquals(OrderDocument.OrderStatus.DELIVERED, OrderDocument.OrderStatus.valueOf("DELIVERED"));
        assertEquals(OrderDocument.OrderStatus.CANCELLED, OrderDocument.OrderStatus.valueOf("CANCELLED"));
    }

    @Test
    @DisplayName("Should test OrderItem nested class - no-args constructor")
    void testOrderItemNoArgsConstructor() {
        OrderDocument.OrderItem item = new OrderDocument.OrderItem();
        assertNotNull(item);
        assertNull(item.getProductId());
    }

    @Test
    @DisplayName("Should test OrderItem nested class - all-args constructor")
    void testOrderItemAllArgsConstructor() {
        OrderDocument.OrderItem item = new OrderDocument.OrderItem(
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
        OrderDocument document = new OrderDocument();
        LocalDateTime now = LocalDateTime.now();

        document.setId("456");
        document.setOrderNumber("ORD-002");
        document.setCustomerId("CUST-002");
        document.setCustomerName("Jane Doe");
        document.setCustomerEmail("jane@example.com");
        document.setTotalAmount(200.0);
        document.setStatus(OrderDocument.OrderStatus.CONFIRMED);
        document.setCreatedAt(now);
        document.setUpdatedAt(now);

        assertEquals("456", document.getId());
        assertEquals("ORD-002", document.getOrderNumber());
        assertEquals("CUST-002", document.getCustomerId());
        assertEquals("Jane Doe", document.getCustomerName());
        assertEquals("jane@example.com", document.getCustomerEmail());
        assertEquals(200.0, document.getTotalAmount());
        assertEquals(OrderDocument.OrderStatus.CONFIRMED, document.getStatus());
        assertEquals(now, document.getCreatedAt());
        assertEquals(now, document.getUpdatedAt());
    }

    @Test
    @DisplayName("Should test equals and hashCode")
    void testEqualsAndHashCode() {
        OrderDocument doc1 = new OrderDocument("123", "ORD-001", "CUST-001", "John", "john@test.com", 100.0, OrderDocument.OrderStatus.PENDING, null, null, null);
        OrderDocument doc2 = new OrderDocument("123", "ORD-001", "CUST-001", "John", "john@test.com", 100.0, OrderDocument.OrderStatus.PENDING, null, null, null);
        OrderDocument doc3 = new OrderDocument("456", "ORD-002", "CUST-002", "Jane", "jane@test.com", 200.0, OrderDocument.OrderStatus.CONFIRMED, null, null, null);

        assertEquals(doc1, doc2);
        assertNotEquals(doc1, doc3);
        assertEquals(doc1.hashCode(), doc2.hashCode());
    }
}
