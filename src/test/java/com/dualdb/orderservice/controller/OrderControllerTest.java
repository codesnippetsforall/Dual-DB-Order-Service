package com.dualdb.orderservice.controller;

import com.dualdb.orderservice.dto.OrderDTO;
import com.dualdb.orderservice.entity.mysql.OrderEntity;
import com.dualdb.orderservice.service.OrderService;
import com.dualdb.orderservice.util.TestDataBuilder;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OrderController.class)
@DisplayName("Order Controller Tests")
class OrderControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @MockBean
    private OrderService orderService;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    private OrderDTO orderDTO;
    
    @BeforeEach
    void setUp() {
        // Use TestDataBuilder for consistent test data
        orderDTO = TestDataBuilder.createOrderDTO(1L);
    }
    
    @Test
    @DisplayName("Should create a new order")
    void testCreateOrder() throws Exception {
        OrderDTO newOrderDTO = TestDataBuilder.createOrderDTO(null); // No ID for new order
        newOrderDTO.setId(null);
        when(orderService.createOrder(any(OrderDTO.class))).thenReturn(orderDTO);
        
        mockMvc.perform(post("/api/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(newOrderDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.orderNumber").value("ORD-000001"))
                .andExpect(jsonPath("$.customerName").value("John Doe"))
                .andExpect(jsonPath("$.customerEmail").value("john.doe@example.com"))
                .andExpect(jsonPath("$.totalAmount").value(150.0))
                .andExpect(jsonPath("$.status").value("PENDING"));
        
        verify(orderService, times(1)).createOrder(any(OrderDTO.class));
    }
    
    @Test
    @DisplayName("Should get order by ID")
    void testGetOrderById() throws Exception {
        when(orderService.getOrderById(1L)).thenReturn(orderDTO);
        
        // Note: Controller accepts String ID to support both MySQL (numeric) and MongoDB (ObjectId)
        mockMvc.perform(get("/api/orders/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.orderNumber").value("ORD-000001"))
                .andExpect(jsonPath("$.customerName").value("John Doe"))
                .andExpect(jsonPath("$.totalAmount").value(150.0))
                .andExpect(jsonPath("$.items").isArray())
                .andExpect(jsonPath("$.items.length()").value(2));
        
        verify(orderService, times(1)).getOrderById(1L);
    }
    
    @Test
    @DisplayName("Should get order by order number")
    void testGetOrderByOrderNumber() throws Exception {
        when(orderService.getOrderByOrderNumber("ORD-000001")).thenReturn(orderDTO);
        
        mockMvc.perform(get("/api/orders/order-number/ORD-000001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderNumber").value("ORD-000001"))
                .andExpect(jsonPath("$.customerId").value("CUST-001"));
        
        verify(orderService, times(1)).getOrderByOrderNumber("ORD-000001");
    }
    
    @Test
    @DisplayName("Should get all orders")
    void testGetAllOrders() throws Exception {
        List<OrderDTO> orders = TestDataBuilder.createOrderDTOList(3);
        when(orderService.getAllOrders()).thenReturn(orders);
        
        mockMvc.perform(get("/api/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[1].id").value(2L))
                .andExpect(jsonPath("$[2].id").value(3L));
        
        verify(orderService, times(1)).getAllOrders();
    }
    
    @Test
    @DisplayName("Should update an existing order")
    void testUpdateOrder() throws Exception {
        OrderDTO updatedDTO = TestDataBuilder.createOrderDTO(1L);
        updatedDTO.setCustomerName("Jane Doe");
        updatedDTO.setTotalAmount(200.0);
        when(orderService.updateOrder(eq(1L), any(OrderDTO.class))).thenReturn(updatedDTO);
        
        mockMvc.perform(put("/api/orders/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updatedDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.customerName").value("Jane Doe"))
                .andExpect(jsonPath("$.totalAmount").value(200.0));
        
        verify(orderService, times(1)).updateOrder(eq(1L), any(OrderDTO.class));
    }
    
    @Test
    @DisplayName("Should update order status")
    void testUpdateOrderStatus() throws Exception {
        OrderDTO confirmedOrder = TestDataBuilder.createOrderDTO(1L);
        confirmedOrder.setStatus(OrderEntity.OrderStatus.CONFIRMED);
        when(orderService.updateOrderStatus(1L, "CONFIRMED")).thenReturn(confirmedOrder);
        
        mockMvc.perform(patch("/api/orders/1/status")
                .param("status", "CONFIRMED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMED"))
                .andExpect(jsonPath("$.id").value(1L));
        
        verify(orderService, times(1)).updateOrderStatus(1L, "CONFIRMED");
    }

    @Test
    @DisplayName("Should return 400 for invalid order status")
    void testUpdateOrderStatusInvalid() throws Exception {
        when(orderService.updateOrderStatus(1L, "INVALID")).thenThrow(new RuntimeException("Invalid order status: INVALID"));
        
        mockMvc.perform(patch("/api/orders/1/status")
                .param("status", "INVALID"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Invalid order status: INVALID"));
        
        verify(orderService, times(1)).updateOrderStatus(1L, "INVALID");
    }
    
    @Test
    @DisplayName("Should delete an order")
    void testDeleteOrder() throws Exception {
        doNothing().when(orderService).deleteOrder(1L);
        
        mockMvc.perform(delete("/api/orders/1"))
                .andExpect(status().isNoContent());
        
        verify(orderService, times(1)).deleteOrder(1L);
    }

    @Test
    @DisplayName("Should return 400 when order not found")
    void testGetOrderByIdNotFound() throws Exception {
        when(orderService.getOrderById(999L)).thenThrow(new RuntimeException("Order not found with id: 999"));
        
        mockMvc.perform(get("/api/orders/999"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Order not found with id: 999"));
        
        verify(orderService, times(1)).getOrderById(999L);
    }
}
