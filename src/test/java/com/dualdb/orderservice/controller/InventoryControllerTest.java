package com.dualdb.orderservice.controller;

import com.dualdb.orderservice.dto.InventoryDTO;
import com.dualdb.orderservice.service.InventoryService;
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

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(InventoryController.class)
@DisplayName("Inventory Controller Tests")
class InventoryControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @MockBean
    private InventoryService inventoryService;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    private InventoryDTO inventoryDTO;
    
    @BeforeEach
    void setUp() {
        // Use TestDataBuilder for consistent test data
        inventoryDTO = TestDataBuilder.createInventoryDTO("PROD-001");
    }
    
    @Test
    @DisplayName("Should create a new inventory item")
    void testCreateInventory() throws Exception {
        InventoryDTO newInventory = TestDataBuilder.createInventoryDTO(null, "PROD-001");
        newInventory.setId(null);
        when(inventoryService.createInventory(any(InventoryDTO.class))).thenReturn(inventoryDTO);
        
        mockMvc.perform(post("/api/inventory")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(newInventory)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.productId").value("PROD-001"))
                .andExpect(jsonPath("$.productName").value("Test Product PROD-001"))
                .andExpect(jsonPath("$.quantity").value(100))
                .andExpect(jsonPath("$.price").value(50.0))
                .andExpect(jsonPath("$.category").value("Electronics"));
        
        verify(inventoryService, times(1)).createInventory(any(InventoryDTO.class));
    }
    
    @Test
    @DisplayName("Should get inventory by ID")
    void testGetInventoryById() throws Exception {
        when(inventoryService.getInventoryById(1L)).thenReturn(inventoryDTO);
        
        // Note: Controller accepts String ID to support both MySQL (numeric) and MongoDB (ObjectId)
        mockMvc.perform(get("/api/inventory/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.productId").value("PROD-001"))
                .andExpect(jsonPath("$.productName").value("Test Product PROD-001"))
                .andExpect(jsonPath("$.quantity").value(100));
        
        verify(inventoryService, times(1)).getInventoryById(1L);
    }
    
    @Test
    @DisplayName("Should get inventory by product ID")
    void testGetInventoryByProductId() throws Exception {
        when(inventoryService.getInventoryByProductId("PROD-001")).thenReturn(inventoryDTO);
        
        mockMvc.perform(get("/api/inventory/product/PROD-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productId").value("PROD-001"))
                .andExpect(jsonPath("$.quantity").value(100));
        
        verify(inventoryService, times(1)).getInventoryByProductId("PROD-001");
    }
    
    @Test
    @DisplayName("Should get all inventory items")
    void testGetAllInventory() throws Exception {
        List<InventoryDTO> inventoryList = TestDataBuilder.createInventoryDTOList(3);
        when(inventoryService.getAllInventory()).thenReturn(inventoryList);
        
        mockMvc.perform(get("/api/inventory"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].productId").value("PROD-001"))
                .andExpect(jsonPath("$[1].productId").value("PROD-002"))
                .andExpect(jsonPath("$[2].productId").value("PROD-003"));
        
        verify(inventoryService, times(1)).getAllInventory();
    }
    
    @Test
    @DisplayName("Should update an existing inventory item")
    void testUpdateInventory() throws Exception {
        InventoryDTO updatedInventory = TestDataBuilder.createInventoryDTO("PROD-001");
        updatedInventory.setQuantity(150);
        updatedInventory.setPrice(75.0);
        when(inventoryService.updateInventory(eq(1L), any(InventoryDTO.class))).thenReturn(updatedInventory);
        
        mockMvc.perform(put("/api/inventory/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updatedInventory)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.quantity").value(150))
                .andExpect(jsonPath("$.price").value(75.0));
        
        verify(inventoryService, times(1)).updateInventory(eq(1L), any(InventoryDTO.class));
    }
    
    @Test
    @DisplayName("Should update inventory quantity")
    void testUpdateQuantity() throws Exception {
        InventoryDTO updatedInventory = TestDataBuilder.createInventoryDTO("PROD-001");
        updatedInventory.setQuantity(200);
        when(inventoryService.updateQuantity("PROD-001", 200)).thenReturn(updatedInventory);
        
        mockMvc.perform(patch("/api/inventory/product/PROD-001/quantity")
                .param("quantity", "200"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productId").value("PROD-001"))
                .andExpect(jsonPath("$.quantity").value(200));
        
        verify(inventoryService, times(1)).updateQuantity("PROD-001", 200);
    }
    
    @Test
    @DisplayName("Should delete an inventory item")
    void testDeleteInventory() throws Exception {
        doNothing().when(inventoryService).deleteInventory(1L);
        
        mockMvc.perform(delete("/api/inventory/1"))
                .andExpect(status().isNoContent());
        
        verify(inventoryService, times(1)).deleteInventory(1L);
    }

    @Test
    @DisplayName("Should return 400 when inventory not found")
    void testGetInventoryByIdNotFound() throws Exception {
        when(inventoryService.getInventoryById(999L)).thenThrow(new RuntimeException("Inventory not found with id: 999"));
        
        mockMvc.perform(get("/api/inventory/999"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Inventory not found with id: 999"));
        
        verify(inventoryService, times(1)).getInventoryById(999L);
    }

    @Test
    @DisplayName("Should return 400 for invalid request body")
    void testCreateInventoryInvalidRequest() throws Exception {
        String invalidJson = "{ invalid json }";
        
        mockMvc.perform(post("/api/inventory")
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidJson))
                .andExpect(status().isBadRequest());
        
        verify(inventoryService, never()).createInventory(any());
    }
}
