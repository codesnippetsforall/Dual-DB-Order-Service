package com.dualdb.orderservice.entity.mysql;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for InventoryEntity
 */
class InventoryEntityTest {

    @Test
    @DisplayName("Should create InventoryEntity with no-args constructor")
    void testNoArgsConstructor() {
        InventoryEntity entity = new InventoryEntity();
        assertNotNull(entity);
        assertNull(entity.getId());
        assertNull(entity.getProductId());
    }

    @Test
    @DisplayName("Should create InventoryEntity with all-args constructor")
    void testAllArgsConstructor() {
        LocalDateTime now = LocalDateTime.now();
        InventoryEntity entity = new InventoryEntity(
                1L,
                "P1",
                "Product 1",
                "Description",
                10,
                25.0,
                "Category",
                now,
                now
        );

        assertEquals(1L, entity.getId());
        assertEquals("P1", entity.getProductId());
        assertEquals("Product 1", entity.getProductName());
        assertEquals("Description", entity.getDescription());
        assertEquals(10, entity.getQuantity());
        assertEquals(25.0, entity.getPrice());
        assertEquals("Category", entity.getCategory());
        assertEquals(now, entity.getCreatedAt());
        assertEquals(now, entity.getUpdatedAt());
    }

    @Test
    @DisplayName("Should set createdAt and updatedAt on onCreate")
    void testOnCreate() {
        InventoryEntity entity = new InventoryEntity();
        entity.onCreate();

        assertNotNull(entity.getCreatedAt());
        assertNotNull(entity.getUpdatedAt());
        assertEquals(entity.getCreatedAt(), entity.getUpdatedAt());
    }

    @Test
    @DisplayName("Should update updatedAt on onUpdate")
    void testOnUpdate() throws InterruptedException {
        InventoryEntity entity = new InventoryEntity();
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
    @DisplayName("Should test setters and getters")
    void testSettersAndGetters() {
        InventoryEntity entity = new InventoryEntity();
        LocalDateTime now = LocalDateTime.now();

        entity.setId(2L);
        entity.setProductId("P2");
        entity.setProductName("Product 2");
        entity.setDescription("Test Description");
        entity.setQuantity(20);
        entity.setPrice(30.0);
        entity.setCategory("Test Category");
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);

        assertEquals(2L, entity.getId());
        assertEquals("P2", entity.getProductId());
        assertEquals("Product 2", entity.getProductName());
        assertEquals("Test Description", entity.getDescription());
        assertEquals(20, entity.getQuantity());
        assertEquals(30.0, entity.getPrice());
        assertEquals("Test Category", entity.getCategory());
        assertEquals(now, entity.getCreatedAt());
        assertEquals(now, entity.getUpdatedAt());
    }

    @Test
    @DisplayName("Should handle null values")
    void testNullValues() {
        InventoryEntity entity = new InventoryEntity();
        entity.setId(null);
        entity.setProductId(null);
        entity.setProductName(null);
        entity.setDescription(null);
        entity.setQuantity(null);
        entity.setPrice(null);
        entity.setCategory(null);
        entity.setCreatedAt(null);
        entity.setUpdatedAt(null);

        assertNull(entity.getId());
        assertNull(entity.getProductId());
        assertNull(entity.getProductName());
        assertNull(entity.getDescription());
        assertNull(entity.getQuantity());
        assertNull(entity.getPrice());
        assertNull(entity.getCategory());
        assertNull(entity.getCreatedAt());
        assertNull(entity.getUpdatedAt());
    }
}
