package com.dualdb.orderservice.mapper;

import com.dualdb.orderservice.dto.InventoryDTO;
import com.dualdb.orderservice.entity.mongo.InventoryDocument;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for InventoryMapper
 */
@SpringBootTest
class InventoryMapperTest {

    @Autowired
    private InventoryMapper inventoryMapper;

    @Test
    @DisplayName("Should return null when toDTOListFromMongo receives null")
    void testToDTOListFromMongoWithNull() {
        List<InventoryDTO> result = inventoryMapper.toDTOListFromMongo(null);
        assertNull(result);
    }

    @Test
    @DisplayName("Should return empty list when toDTOListFromMongo receives empty list")
    void testToDTOListFromMongoWithEmptyList() {
        List<InventoryDocument> documents = new ArrayList<>();
        List<InventoryDTO> result = inventoryMapper.toDTOListFromMongo(documents);
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Should convert list of InventoryDocument to list of InventoryDTO")
    void testToDTOListFromMongoWithDocuments() {
        List<InventoryDocument> documents = new ArrayList<>();
        
        InventoryDocument doc1 = new InventoryDocument();
        doc1.setId("123");
        doc1.setProductId("P1");
        doc1.setProductName("Product 1");
        doc1.setDescription("Description 1");
        doc1.setQuantity(10);
        doc1.setPrice(25.0);
        doc1.setCategory("Category 1");
        doc1.setCreatedAt(LocalDateTime.now());
        doc1.setUpdatedAt(LocalDateTime.now());
        
        InventoryDocument doc2 = new InventoryDocument();
        doc2.setId("456");
        doc2.setProductId("P2");
        doc2.setProductName("Product 2");
        doc2.setDescription("Description 2");
        doc2.setQuantity(20);
        doc2.setPrice(30.0);
        doc2.setCategory("Category 2");
        doc2.setCreatedAt(LocalDateTime.now());
        doc2.setUpdatedAt(LocalDateTime.now());
        
        documents.add(doc1);
        documents.add(doc2);
        
        List<InventoryDTO> result = inventoryMapper.toDTOListFromMongo(documents);
        
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("P1", result.get(0).getProductId());
        assertEquals("P2", result.get(1).getProductId());
    }

    @Test
    @DisplayName("Should handle documents with null fields")
    void testToDTOListFromMongoWithNullFields() {
        List<InventoryDocument> documents = new ArrayList<>();
        
        InventoryDocument doc = new InventoryDocument();
        doc.setId(null);
        doc.setProductId(null);
        documents.add(doc);
        
        List<InventoryDTO> result = inventoryMapper.toDTOListFromMongo(documents);
        
        assertNotNull(result);
        assertEquals(1, result.size());
        assertNotNull(result.get(0));
    }
}
