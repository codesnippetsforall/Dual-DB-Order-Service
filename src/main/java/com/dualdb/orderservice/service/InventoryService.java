package com.dualdb.orderservice.service;

import com.dualdb.orderservice.dto.InventoryDTO;

import java.util.List;

public interface InventoryService {
    InventoryDTO createInventory(InventoryDTO inventoryDTO);
    InventoryDTO getInventoryById(Long id);
    InventoryDTO getInventoryByProductId(String productId);
    List<InventoryDTO> getAllInventory();
    InventoryDTO updateInventory(Long id, InventoryDTO inventoryDTO);
    void deleteInventory(Long id);
    InventoryDTO updateQuantity(String productId, Integer quantity);
}
