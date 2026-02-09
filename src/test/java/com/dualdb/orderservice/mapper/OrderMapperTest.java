package com.dualdb.orderservice.mapper;

import com.dualdb.orderservice.dto.OrderDTO;
import com.dualdb.orderservice.entity.mongo.OrderDocument;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for OrderMapper
 */
@SpringBootTest
class OrderMapperTest {

    @Autowired
    private OrderMapper orderMapper;

    @Test
    @DisplayName("Should return null when toDTOListFromMongo receives null")
    void testToDTOListFromMongoWithNull() {
        List<OrderDTO> result = orderMapper.toDTOListFromMongo(null);
        assertNull(result);
    }

    @Test
    @DisplayName("Should return empty list when toDTOListFromMongo receives empty list")
    void testToDTOListFromMongoWithEmptyList() {
        List<OrderDocument> documents = new ArrayList<>();
        List<OrderDTO> result = orderMapper.toDTOListFromMongo(documents);
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Should convert list of OrderDocument to list of OrderDTO")
    void testToDTOListFromMongoWithDocuments() {
        List<OrderDocument> documents = new ArrayList<>();
        
        OrderDocument doc1 = new OrderDocument();
        doc1.setId("123");
        doc1.setOrderNumber("ORD-001");
        doc1.setCustomerId("CUST-001");
        doc1.setCustomerName("John Doe");
        doc1.setCustomerEmail("john@example.com");
        doc1.setTotalAmount(100.0);
        doc1.setStatus(OrderDocument.OrderStatus.PENDING);
        doc1.setCreatedAt(LocalDateTime.now());
        doc1.setUpdatedAt(LocalDateTime.now());
        
        OrderDocument doc2 = new OrderDocument();
        doc2.setId("456");
        doc2.setOrderNumber("ORD-002");
        doc2.setCustomerId("CUST-002");
        doc2.setCustomerName("Jane Doe");
        doc2.setCustomerEmail("jane@example.com");
        doc2.setTotalAmount(200.0);
        doc2.setStatus(OrderDocument.OrderStatus.CONFIRMED);
        doc2.setCreatedAt(LocalDateTime.now());
        doc2.setUpdatedAt(LocalDateTime.now());
        
        documents.add(doc1);
        documents.add(doc2);
        
        List<OrderDTO> result = orderMapper.toDTOListFromMongo(documents);
        
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("ORD-001", result.get(0).getOrderNumber());
        assertEquals("ORD-002", result.get(1).getOrderNumber());
    }

    @Test
    @DisplayName("Should handle documents with null fields")
    void testToDTOListFromMongoWithNullFields() {
        List<OrderDocument> documents = new ArrayList<>();
        
        OrderDocument doc = new OrderDocument();
        doc.setId(null);
        doc.setOrderNumber(null);
        documents.add(doc);
        
        List<OrderDTO> result = orderMapper.toDTOListFromMongo(documents);
        
        assertNotNull(result);
        assertEquals(1, result.size());
        assertNotNull(result.get(0));
    }
}
