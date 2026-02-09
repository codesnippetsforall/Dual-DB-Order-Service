package com.dualdb.orderservice.service;

import com.dualdb.orderservice.dto.InventoryDTO;
import com.dualdb.orderservice.dto.OrderDTO;
import com.dualdb.orderservice.entity.mongo.OrderDocument;
import com.dualdb.orderservice.entity.mysql.OrderEntity;
import com.dualdb.orderservice.mapper.OrderMapper;
import com.dualdb.orderservice.repository.mongo.OrderMongoRepository;
import com.dualdb.orderservice.repository.mysql.OrderRepository;
import com.dualdb.orderservice.service.impl.OrderServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {
    
    @Mock
    private OrderRepository orderRepository;
    
    @Mock
    private OrderMongoRepository orderMongoRepository;
    
    @Mock
    private OrderMapper orderMapper;
    
    @Mock
    private InventoryService inventoryService;
    
    @InjectMocks
    private OrderServiceImpl orderService;
    
    private OrderDTO orderDTO;
    private OrderEntity orderEntity;
    private InventoryDTO inventoryDTO;
    
    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(orderService, "databaseType", "mysql");
        // Inject repositories using setters (they use @Autowired(required = false))
        ReflectionTestUtils.setField(orderService, "orderRepository", orderRepository);
        ReflectionTestUtils.setField(orderService, "orderMongoRepository", null);
        
        orderDTO = new OrderDTO();
        orderDTO.setOrderNumber("ORD-123456");
        orderDTO.setCustomerId("CUST-001");
        orderDTO.setCustomerName("John Doe");
        orderDTO.setCustomerEmail("john.doe@example.com");
        orderDTO.setTotalAmount(100.0);
        orderDTO.setStatus(OrderEntity.OrderStatus.PENDING);
        
        OrderDTO.OrderItemDTO item = new OrderDTO.OrderItemDTO();
        item.setProductId("PROD-001");
        item.setProductName("Test Product");
        item.setQuantity(2);
        item.setPrice(50.0);
        item.setSubtotal(100.0);
        orderDTO.setItems(Arrays.asList(item));
        
        orderEntity = new OrderEntity();
        orderEntity.setId(1L);
        orderEntity.setOrderNumber("ORD-123456");
        orderEntity.setCustomerId("CUST-001");
        orderEntity.setCustomerName("John Doe");
        orderEntity.setCustomerEmail("john.doe@example.com");
        orderEntity.setTotalAmount(100.0);
        orderEntity.setStatus(OrderEntity.OrderStatus.PENDING);
        
        inventoryDTO = new InventoryDTO();
        inventoryDTO.setId(1L);
        inventoryDTO.setProductId("PROD-001");
        inventoryDTO.setProductName("Test Product");
        inventoryDTO.setQuantity(10);
        inventoryDTO.setPrice(50.0);
    }
    
    @Test
    void testCreateOrder() {
        // getInventoryByProductId is called twice: once for validation, once for updating quantities
        when(inventoryService.getInventoryByProductId("PROD-001")).thenReturn(inventoryDTO);
        when(inventoryService.updateInventory(anyLong(), any(InventoryDTO.class))).thenReturn(inventoryDTO);
        when(orderMapper.toEntity(any(OrderDTO.class))).thenReturn(orderEntity);
        when(orderRepository.save(any(OrderEntity.class))).thenReturn(orderEntity);
        when(orderMapper.toDTO(any(OrderEntity.class))).thenReturn(orderDTO);
        
        OrderDTO result = orderService.createOrder(orderDTO);
        
        assertNotNull(result);
        // Called twice: once for validation, once for updating quantities
        verify(inventoryService, times(2)).getInventoryByProductId("PROD-001");
        verify(inventoryService, times(1)).updateInventory(anyLong(), any(InventoryDTO.class));
        verify(orderRepository, times(1)).save(any(OrderEntity.class));
    }
    
    @Test
    void testGetOrderById() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(orderEntity));
        when(orderMapper.toDTO(any(OrderEntity.class))).thenReturn(orderDTO);
        
        OrderDTO result = orderService.getOrderById(1L);
        
        assertNotNull(result);
        verify(orderRepository, times(1)).findById(1L);
    }
    
    @Test
    void testGetOrderByIdNotFound() {
        when(orderRepository.findById(1L)).thenReturn(Optional.empty());
        
        assertThrows(RuntimeException.class, () -> orderService.getOrderById(1L));
    }
    
    @Test
    void testGetAllOrders() {
        List<OrderEntity> entities = Arrays.asList(orderEntity);
        when(orderRepository.findAll()).thenReturn(entities);
        when(orderMapper.toDTOList(anyList())).thenReturn(Arrays.asList(orderDTO));
        
        List<OrderDTO> result = orderService.getAllOrders();
        
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(orderRepository, times(1)).findAll();
    }
    
    @Test
    void testUpdateOrder() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(orderEntity));
        when(orderMapper.toDTO(any(OrderEntity.class))).thenReturn(orderDTO);
        when(orderMapper.toEntity(any(OrderDTO.class))).thenReturn(orderEntity);
        when(orderRepository.save(any(OrderEntity.class))).thenReturn(orderEntity);
        
        OrderDTO result = orderService.updateOrder(1L, orderDTO);
        
        assertNotNull(result);
        verify(orderRepository, times(1)).findById(1L);
        verify(orderRepository, times(1)).save(any(OrderEntity.class));
    }
    
    @Test
    void testDeleteOrder() {
        doNothing().when(orderRepository).deleteById(1L);
        
        orderService.deleteOrder(1L);
        
        verify(orderRepository, times(1)).deleteById(1L);
    }
}
