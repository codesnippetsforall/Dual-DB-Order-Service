package com.dualdb.orderservice.controller;

import com.dualdb.orderservice.dto.InventoryDTO;
import com.dualdb.orderservice.service.InventoryService;
import com.dualdb.orderservice.util.MongoIdConverter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
@Tag(name = "Inventory Management", description = "APIs for managing inventory")
public class InventoryController {
    
    private final InventoryService inventoryService;
    
    @PostMapping
    @Operation(summary = "Create inventory item", description = "Creates a new inventory item")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Inventory item created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input data"),
        @ApiResponse(responseCode = "409", description = "Product already exists")
    })
    public ResponseEntity<InventoryDTO> createInventory(@Valid @RequestBody InventoryDTO inventoryDTO) {
        InventoryDTO created = inventoryService.createInventory(inventoryDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get inventory by ID", description = "Retrieves an inventory item by its ID (supports both numeric IDs for MySQL and ObjectId strings for MongoDB)")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Inventory item found"),
        @ApiResponse(responseCode = "404", description = "Inventory item not found")
    })
    public ResponseEntity<InventoryDTO> getInventoryById(
            @Parameter(description = "Inventory ID (numeric for MySQL or ObjectId string for MongoDB)") @PathVariable String id) {
        Long inventoryId = MongoIdConverter.toLong(id);
        InventoryDTO inventory = inventoryService.getInventoryById(inventoryId);
        return ResponseEntity.ok(inventory);
    }
    
    @GetMapping("/product/{productId}")
    @Operation(summary = "Get inventory by product ID", description = "Retrieves an inventory item by product ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Inventory item found"),
        @ApiResponse(responseCode = "404", description = "Inventory item not found")
    })
    public ResponseEntity<InventoryDTO> getInventoryByProductId(
            @Parameter(description = "Product ID") @PathVariable String productId) {
        InventoryDTO inventory = inventoryService.getInventoryByProductId(productId);
        return ResponseEntity.ok(inventory);
    }
    
    @GetMapping
    @Operation(summary = "Get all inventory items", description = "Retrieves all inventory items")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Inventory items retrieved successfully")
    })
    public ResponseEntity<List<InventoryDTO>> getAllInventory() {
        List<InventoryDTO> inventory = inventoryService.getAllInventory();
        return ResponseEntity.ok(inventory);
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "Update inventory item", description = "Updates an existing inventory item")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Inventory item updated successfully"),
        @ApiResponse(responseCode = "404", description = "Inventory item not found"),
        @ApiResponse(responseCode = "400", description = "Invalid input data")
    })
    public ResponseEntity<InventoryDTO> updateInventory(
            @Parameter(description = "Inventory ID (numeric for MySQL or ObjectId string for MongoDB)") @PathVariable String id,
            @Valid @RequestBody InventoryDTO inventoryDTO) {
        Long inventoryId = MongoIdConverter.toLong(id);
        InventoryDTO updated = inventoryService.updateInventory(inventoryId, inventoryDTO);
        return ResponseEntity.ok(updated);
    }
    
    @PatchMapping("/product/{productId}/quantity")
    @Operation(summary = "Update inventory quantity", description = "Updates the quantity of an inventory item")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Quantity updated successfully"),
        @ApiResponse(responseCode = "404", description = "Inventory item not found")
    })
    public ResponseEntity<InventoryDTO> updateQuantity(
            @Parameter(description = "Product ID") @PathVariable String productId,
            @Parameter(description = "New quantity") @RequestParam Integer quantity) {
        InventoryDTO updated = inventoryService.updateQuantity(productId, quantity);
        return ResponseEntity.ok(updated);
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete inventory item", description = "Deletes an inventory item by its ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Inventory item deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Inventory item not found")
    })
    public ResponseEntity<Void> deleteInventory(
            @Parameter(description = "Inventory ID (numeric for MySQL or ObjectId string for MongoDB)") @PathVariable String id) {
        Long inventoryId = MongoIdConverter.toLong(id);
        inventoryService.deleteInventory(inventoryId);
        return ResponseEntity.noContent().build();
    }
}
