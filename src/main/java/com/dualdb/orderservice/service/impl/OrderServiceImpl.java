package com.dualdb.orderservice.service.impl;

import com.dualdb.orderservice.dto.InventoryDTO;
import com.dualdb.orderservice.dto.OrderDTO;
import com.dualdb.orderservice.entity.mongo.OrderDocument;
import com.dualdb.orderservice.entity.mysql.OrderEntity;
import com.dualdb.orderservice.mapper.OrderMapper;
import com.dualdb.orderservice.repository.mongo.OrderMongoRepository;
import com.dualdb.orderservice.repository.mysql.OrderRepository;
import com.dualdb.orderservice.service.InventoryService;
import com.dualdb.orderservice.service.OrderService;
import com.dualdb.orderservice.util.MongoIdConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class OrderServiceImpl implements OrderService {
    
    private OrderRepository orderRepository;
    private OrderMongoRepository orderMongoRepository;
    private final OrderMapper orderMapper;
    private final InventoryService inventoryService;
    
    @Value("${app.database}")
    private String databaseType;
    
    @Autowired(required = false)
    public void setOrderRepository(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }
    
    @Autowired(required = false)
    public void setOrderMongoRepository(OrderMongoRepository orderMongoRepository) {
        this.orderMongoRepository = orderMongoRepository;
    }
    
    public OrderServiceImpl(OrderMapper orderMapper, InventoryService inventoryService) {
        this.orderMapper = orderMapper;
        this.inventoryService = inventoryService;
    }
    
    @Override
    @Transactional
    public OrderDTO createOrder(OrderDTO orderDTO) {
        // Validate inventory availability
        validateInventoryAvailability(orderDTO);
        
        // Update inventory quantities
        updateInventoryQuantities(orderDTO);
        
        // Set default status if not provided
        if (orderDTO.getStatus() == null) {
            orderDTO.setStatus(OrderEntity.OrderStatus.PENDING);
        }
        
        // Generate order number if not provided
        if (orderDTO.getOrderNumber() == null || orderDTO.getOrderNumber().isEmpty()) {
            orderDTO.setOrderNumber("ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        }
        
        orderDTO.setCreatedAt(LocalDateTime.now());
        orderDTO.setUpdatedAt(LocalDateTime.now());
        
        if ("mysql".equals(databaseType)) {
            if (orderRepository == null) {
                throw new RuntimeException("MySQL repository is not available. Please check database configuration.");
            }
            OrderEntity entity = orderMapper.toEntity(orderDTO);
            OrderEntity saved = orderRepository.save(entity);
            return orderMapper.toDTO(saved);
        } else {
            if (orderMongoRepository == null) {
                throw new RuntimeException("MongoDB repository is not available. Please check database configuration.");
            }
            OrderDocument document = orderMapper.toDocument(orderDTO);
            OrderDocument saved = orderMongoRepository.save(document);
            OrderDTO result = orderMapper.toDTO(saved);
            result.setId(MongoIdConverter.toLong(saved.getId()));
            return result;
        }
    }
    
    @Override
    public OrderDTO getOrderById(Long id) {
        if ("mysql".equals(databaseType)) {
            if (orderRepository == null) {
                throw new RuntimeException("MySQL repository is not available. Please check database configuration.");
            }
            OrderEntity entity = orderRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Order not found with id: " + id));
            return orderMapper.toDTO(entity);
        } else {
            if (orderMongoRepository == null) {
                throw new RuntimeException("MongoDB repository is not available. Please check database configuration.");
            }
            // For MongoDB, find by converting ID to string and searching all documents
            List<OrderDocument> allDocs = orderMongoRepository.findAll();
            OrderDocument document = allDocs.stream()
                    .filter(doc -> MongoIdConverter.toLong(doc.getId()).equals(id))
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("Order not found with id: " + id));
            OrderDTO dto = orderMapper.toDTO(document);
            dto.setId(MongoIdConverter.toLong(document.getId()));
            return dto;
        }
    }
    
    @Override
    public OrderDTO getOrderByOrderNumber(String orderNumber) {
        if ("mysql".equals(databaseType)) {
            if (orderRepository == null) {
                throw new RuntimeException("MySQL repository is not available. Please check database configuration.");
            }
            OrderEntity entity = orderRepository.findByOrderNumber(orderNumber)
                    .orElseThrow(() -> new RuntimeException("Order not found with order number: " + orderNumber));
            return orderMapper.toDTO(entity);
        } else {
            if (orderMongoRepository == null) {
                throw new RuntimeException("MongoDB repository is not available. Please check database configuration.");
            }
            OrderDocument document = orderMongoRepository.findByOrderNumber(orderNumber)
                    .orElseThrow(() -> new RuntimeException("Order not found with order number: " + orderNumber));
            OrderDTO dto = orderMapper.toDTO(document);
            dto.setId(MongoIdConverter.toLong(document.getId()));
            return dto;
        }
    }
    
    @Override
    public List<OrderDTO> getAllOrders() {
        if ("mysql".equals(databaseType)) {
            if (orderRepository == null) {
                throw new RuntimeException("MySQL repository is not available. Please check database configuration.");
            }
            return orderMapper.toDTOList(orderRepository.findAll());
        } else {
            if (orderMongoRepository == null) {
                throw new RuntimeException("MongoDB repository is not available. Please check database configuration.");
            }
            List<OrderDocument> documents = orderMongoRepository.findAll();
            return documents.stream()
                    .map(doc -> {
                        OrderDTO dto = orderMapper.toDTO(doc);
                        dto.setId(MongoIdConverter.toLong(doc.getId()));
                        return dto;
                    })
                    .toList();
        }
    }
    
    @Override
    @Transactional
    public OrderDTO updateOrder(Long id, OrderDTO orderDTO) {
        OrderDTO existingOrder = getOrderById(id);
        
        // Update fields
        orderDTO.setId(existingOrder.getId());
        orderDTO.setOrderNumber(existingOrder.getOrderNumber());
        orderDTO.setCreatedAt(existingOrder.getCreatedAt());
        orderDTO.setUpdatedAt(LocalDateTime.now());
        
        if ("mysql".equals(databaseType)) {
            if (orderRepository == null) {
                throw new RuntimeException("MySQL repository is not available. Please check database configuration.");
            }
            OrderEntity entity = orderMapper.toEntity(orderDTO);
            OrderEntity saved = orderRepository.save(entity);
            return orderMapper.toDTO(saved);
        } else {
            if (orderMongoRepository == null) {
                throw new RuntimeException("MongoDB repository is not available. Please check database configuration.");
            }
            // For MongoDB, find by orderNumber since we can't reliably convert Long to ObjectId
            OrderDocument existingDoc = orderMongoRepository.findByOrderNumber(orderDTO.getOrderNumber())
                    .orElseThrow(() -> new RuntimeException("Order not found"));
            OrderDocument document = orderMapper.toDocument(orderDTO);
            document.setId(existingDoc.getId());
            OrderDocument saved = orderMongoRepository.save(document);
            OrderDTO result = orderMapper.toDTO(saved);
            result.setId(MongoIdConverter.toLong(saved.getId()));
            return result;
        }
    }
    
    @Override
    @Transactional
    public void deleteOrder(Long id) {
        if ("mysql".equals(databaseType)) {
            if (orderRepository == null) {
                throw new RuntimeException("MySQL repository is not available. Please check database configuration.");
            }
            orderRepository.deleteById(id);
        } else {
            if (orderMongoRepository == null) {
                throw new RuntimeException("MongoDB repository is not available. Please check database configuration.");
            }
            // For MongoDB, find document and delete by its ObjectId
            List<OrderDocument> allDocs = orderMongoRepository.findAll();
            OrderDocument document = allDocs.stream()
                    .filter(doc -> MongoIdConverter.toLong(doc.getId()).equals(id))
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("Order not found with id: " + id));
            orderMongoRepository.deleteById(document.getId());
        }
    }
    
    @Override
    @Transactional
    public OrderDTO updateOrderStatus(Long id, String status) {
        OrderDTO orderDTO = getOrderById(id);
        try {
            orderDTO.setStatus(OrderEntity.OrderStatus.valueOf(status.toUpperCase()));
            return updateOrder(id, orderDTO);
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid order status: " + status);
        }
    }
    
    private void validateInventoryAvailability(OrderDTO orderDTO) {
        for (OrderDTO.OrderItemDTO item : orderDTO.getItems()) {
            InventoryDTO inventory = inventoryService.getInventoryByProductId(item.getProductId());
            if (inventory.getQuantity() < item.getQuantity()) {
                throw new RuntimeException("Insufficient inventory for product: " + item.getProductName() + 
                        ". Available: " + inventory.getQuantity() + ", Requested: " + item.getQuantity());
            }
        }
    }
    
    private void updateInventoryQuantities(OrderDTO orderDTO) {
        for (OrderDTO.OrderItemDTO item : orderDTO.getItems()) {
            InventoryDTO inventory = inventoryService.getInventoryByProductId(item.getProductId());
            inventory.setQuantity(inventory.getQuantity() - item.getQuantity());
            inventoryService.updateInventory(inventory.getId(), inventory);
        }
    }
}
