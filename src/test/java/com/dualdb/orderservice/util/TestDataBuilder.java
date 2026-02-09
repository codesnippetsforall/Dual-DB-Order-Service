package com.dualdb.orderservice.util;

import com.dualdb.orderservice.dto.InventoryDTO;
import com.dualdb.orderservice.dto.OrderDTO;
import com.dualdb.orderservice.entity.mongo.InventoryDocument;
import com.dualdb.orderservice.entity.mongo.OrderDocument;
import com.dualdb.orderservice.entity.mysql.InventoryEntity;
import com.dualdb.orderservice.entity.mysql.OrderEntity;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

/**
 * Test data builder utility for creating mock test data
 * This helps maintain consistency across all test classes
 */
public class TestDataBuilder {

    // Order DTOs
    public static OrderDTO createOrderDTO(Long id) {
        OrderDTO dto = new OrderDTO();
        dto.setId(id);
        dto.setOrderNumber("ORD-" + String.format("%06d", id));
        dto.setCustomerId("CUST-001");
        dto.setCustomerName("John Doe");
        dto.setCustomerEmail("john.doe@example.com");
        dto.setTotalAmount(150.0);
        dto.setStatus(OrderEntity.OrderStatus.PENDING);
        dto.setCreatedAt(LocalDateTime.now());
        dto.setUpdatedAt(LocalDateTime.now());
        
        OrderDTO.OrderItemDTO item1 = createOrderItemDTO("PROD-001", "Laptop", 1, 1000.0);
        OrderDTO.OrderItemDTO item2 = createOrderItemDTO("PROD-002", "Mouse", 2, 25.0);
        dto.setItems(Arrays.asList(item1, item2));
        
        return dto;
    }

    public static OrderDTO.OrderItemDTO createOrderItemDTO(String productId, String productName, int quantity, double price) {
        OrderDTO.OrderItemDTO item = new OrderDTO.OrderItemDTO();
        item.setProductId(productId);
        item.setProductName(productName);
        item.setQuantity(quantity);
        item.setPrice(price);
        item.setSubtotal(quantity * price);
        return item;
    }

    // Order Entities (MySQL)
    public static OrderEntity createOrderEntity(Long id) {
        OrderEntity entity = new OrderEntity();
        entity.setId(id);
        entity.setOrderNumber("ORD-" + String.format("%06d", id));
        entity.setCustomerId("CUST-001");
        entity.setCustomerName("John Doe");
        entity.setCustomerEmail("john.doe@example.com");
        entity.setTotalAmount(150.0);
        entity.setStatus(OrderEntity.OrderStatus.PENDING);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setUpdatedAt(LocalDateTime.now());
        
        OrderEntity.OrderItem item1 = createOrderItemEntity("PROD-001", "Laptop", 1, 1000.0);
        OrderEntity.OrderItem item2 = createOrderItemEntity("PROD-002", "Mouse", 2, 25.0);
        entity.setItems(Arrays.asList(item1, item2));
        
        return entity;
    }

    public static OrderEntity.OrderItem createOrderItemEntity(String productId, String productName, int quantity, double price) {
        OrderEntity.OrderItem item = new OrderEntity.OrderItem();
        item.setProductId(productId);
        item.setProductName(productName);
        item.setQuantity(quantity);
        item.setPrice(price);
        item.setSubtotal(quantity * price);
        return item;
    }

    // Order Documents (MongoDB)
    public static OrderDocument createOrderDocument(String id) {
        OrderDocument doc = new OrderDocument();
        doc.setId(id);
        doc.setOrderNumber("ORD-123456");
        doc.setCustomerId("CUST-001");
        doc.setCustomerName("John Doe");
        doc.setCustomerEmail("john.doe@example.com");
        doc.setTotalAmount(150.0);
        doc.setStatus(OrderDocument.OrderStatus.PENDING);
        doc.setCreatedAt(LocalDateTime.now());
        doc.setUpdatedAt(LocalDateTime.now());
        
        OrderDocument.OrderItem item1 = createOrderItemDocument("PROD-001", "Laptop", 1, 1000.0);
        OrderDocument.OrderItem item2 = createOrderItemDocument("PROD-002", "Mouse", 2, 25.0);
        doc.setItems(Arrays.asList(item1, item2));
        
        return doc;
    }

    public static OrderDocument.OrderItem createOrderItemDocument(String productId, String productName, int quantity, double price) {
        OrderDocument.OrderItem item = new OrderDocument.OrderItem();
        item.setProductId(productId);
        item.setProductName(productName);
        item.setQuantity(quantity);
        item.setPrice(price);
        item.setSubtotal(quantity * price);
        return item;
    }

    // Inventory DTOs
    public static InventoryDTO createInventoryDTO(Long id, String productId) {
        InventoryDTO dto = new InventoryDTO();
        dto.setId(id);
        dto.setProductId(productId);
        dto.setProductName("Test Product " + productId);
        dto.setDescription("Test Description for " + productId);
        dto.setQuantity(100);
        dto.setPrice(50.0);
        dto.setCategory("Electronics");
        dto.setCreatedAt(LocalDateTime.now());
        dto.setUpdatedAt(LocalDateTime.now());
        return dto;
    }

    public static InventoryDTO createInventoryDTO(String productId) {
        return createInventoryDTO(1L, productId);
    }

    // Inventory Entities (MySQL)
    public static InventoryEntity createInventoryEntity(Long id, String productId) {
        InventoryEntity entity = new InventoryEntity();
        entity.setId(id);
        entity.setProductId(productId);
        entity.setProductName("Test Product " + productId);
        entity.setDescription("Test Description for " + productId);
        entity.setQuantity(100);
        entity.setPrice(50.0);
        entity.setCategory("Electronics");
        entity.setCreatedAt(LocalDateTime.now());
        entity.setUpdatedAt(LocalDateTime.now());
        return entity;
    }

    public static InventoryEntity createInventoryEntity(String productId) {
        return createInventoryEntity(1L, productId);
    }

    // Inventory Documents (MongoDB)
    public static InventoryDocument createInventoryDocument(String id, String productId) {
        InventoryDocument doc = new InventoryDocument();
        doc.setId(id);
        doc.setProductId(productId);
        doc.setProductName("Test Product " + productId);
        doc.setDescription("Test Description for " + productId);
        doc.setQuantity(100);
        doc.setPrice(50.0);
        doc.setCategory("Electronics");
        doc.setCreatedAt(LocalDateTime.now());
        doc.setUpdatedAt(LocalDateTime.now());
        return doc;
    }

    // List builders
    public static List<OrderDTO> createOrderDTOList(int count) {
        return Arrays.asList(
            createOrderDTO(1L),
            createOrderDTO(2L),
            createOrderDTO(3L)
        ).subList(0, Math.min(count, 3));
    }

    public static List<InventoryDTO> createInventoryDTOList(int count) {
        return Arrays.asList(
            createInventoryDTO(1L, "PROD-001"),
            createInventoryDTO(2L, "PROD-002"),
            createInventoryDTO(3L, "PROD-003")
        ).subList(0, Math.min(count, 3));
    }
}
