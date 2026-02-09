package com.dualdb.orderservice.entity.mongo;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for InventoryDocument entity
 */
class InventoryDocumentTest {

    @Test
    @DisplayName("Should create InventoryDocument with no-args constructor")
    void testNoArgsConstructor() {
        InventoryDocument document = new InventoryDocument();
        assertNotNull(document);
        assertNull(document.getId());
        assertNull(document.getProductId());
    }

    @Test
    @DisplayName("Should create InventoryDocument with all-args constructor")
    void testAllArgsConstructor() {
        LocalDateTime now = LocalDateTime.now();
        InventoryDocument document = new InventoryDocument(
                "123",
                "P1",
                "Product 1",
                "Description",
                10,
                25.0,
                "Category",
                now,
                now
        );

        assertEquals("123", document.getId());
        assertEquals("P1", document.getProductId());
        assertEquals("Product 1", document.getProductName());
        assertEquals("Description", document.getDescription());
        assertEquals(10, document.getQuantity());
        assertEquals(25.0, document.getPrice());
        assertEquals("Category", document.getCategory());
        assertEquals(now, document.getCreatedAt());
        assertEquals(now, document.getUpdatedAt());
    }

    @Test
    @DisplayName("Should test setters and getters")
    void testSettersAndGetters() {
        InventoryDocument document = new InventoryDocument();
        LocalDateTime now = LocalDateTime.now();

        document.setId("456");
        document.setProductId("P2");
        document.setProductName("Product 2");
        document.setDescription("Test Description");
        document.setQuantity(20);
        document.setPrice(30.0);
        document.setCategory("Test Category");
        document.setCreatedAt(now);
        document.setUpdatedAt(now);

        assertEquals("456", document.getId());
        assertEquals("P2", document.getProductId());
        assertEquals("Product 2", document.getProductName());
        assertEquals("Test Description", document.getDescription());
        assertEquals(20, document.getQuantity());
        assertEquals(30.0, document.getPrice());
        assertEquals("Test Category", document.getCategory());
        assertEquals(now, document.getCreatedAt());
        assertEquals(now, document.getUpdatedAt());
    }

    @Test
    @DisplayName("Should test equals and hashCode")
    void testEqualsAndHashCode() {
        LocalDateTime now = LocalDateTime.now();
        InventoryDocument doc1 = new InventoryDocument("123", "P1", "Product 1", "Desc", 10, 25.0, "Cat", now, now);
        InventoryDocument doc2 = new InventoryDocument("123", "P1", "Product 1", "Desc", 10, 25.0, "Cat", now, now);
        InventoryDocument doc3 = new InventoryDocument("456", "P2", "Product 2", "Desc2", 20, 30.0, "Cat2", now, now);

        assertEquals(doc1, doc2);
        assertNotEquals(doc1, doc3);
        assertEquals(doc1.hashCode(), doc2.hashCode());
    }

    @Test
    @DisplayName("Should handle null values")
    void testNullValues() {
        InventoryDocument document = new InventoryDocument();
        document.setId(null);
        document.setProductId(null);
        document.setProductName(null);
        document.setDescription(null);
        document.setQuantity(null);
        document.setPrice(null);
        document.setCategory(null);
        document.setCreatedAt(null);
        document.setUpdatedAt(null);

        assertNull(document.getId());
        assertNull(document.getProductId());
        assertNull(document.getProductName());
        assertNull(document.getDescription());
        assertNull(document.getQuantity());
        assertNull(document.getPrice());
        assertNull(document.getCategory());
        assertNull(document.getCreatedAt());
        assertNull(document.getUpdatedAt());
    }
}
