package com.dualdb.orderservice.service;

import com.dualdb.orderservice.dto.OrderDTO;

import java.util.List;

public interface OrderService {
    OrderDTO createOrder(OrderDTO orderDTO);
    OrderDTO getOrderById(Long id);
    OrderDTO getOrderByOrderNumber(String orderNumber);
    List<OrderDTO> getAllOrders();
    OrderDTO updateOrder(Long id, OrderDTO orderDTO);
    void deleteOrder(Long id);
    OrderDTO updateOrderStatus(Long id, String status);
}
