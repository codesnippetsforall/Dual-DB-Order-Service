package com.dualdb.orderservice.service;

import com.dualdb.orderservice.dto.InventoryDTO;
import com.dualdb.orderservice.entity.mongo.InventoryDocument;
import com.dualdb.orderservice.entity.mysql.InventoryEntity;
import com.dualdb.orderservice.mapper.InventoryMapper;
import com.dualdb.orderservice.repository.mongo.InventoryMongoRepository;
import com.dualdb.orderservice.repository.mysql.InventoryRepository;
import com.dualdb.orderservice.service.impl.InventoryServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryServiceImplTest {
    
    @Mock
    private InventoryRepository inventoryRepository;
    
    @Mock
    private InventoryMongoRepository inventoryMongoRepository;
    
    @Mock
    private InventoryMapper inventoryMapper;
    
    @InjectMocks
    private InventoryServiceImpl inventoryService;
    
    private InventoryDTO inventoryDTO;
    private InventoryEntity inventoryEntity;
    
    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(inventoryService, "databaseType", "mysql");
        // Inject repositories using setters (they use @Autowired(required = false))
        ReflectionTestUtils.setField(inventoryService, "inventoryRepository", inventoryRepository);
        ReflectionTestUtils.setField(inventoryService, "inventoryMongoRepository", null);
        
        inventoryDTO = new InventoryDTO();
        inventoryDTO.setProductId("PROD-001");
        inventoryDTO.setProductName("Test Product");
        inventoryDTO.setDescription("Test Description");
        inventoryDTO.setQuantity(10);
        inventoryDTO.setPrice(50.0);
        inventoryDTO.setCategory("Electronics");
        
        inventoryEntity = new InventoryEntity();
        inventoryEntity.setId(1L);
        inventoryEntity.setProductId("PROD-001");
        inventoryEntity.setProductName("Test Product");
        inventoryEntity.setDescription("Test Description");
        inventoryEntity.setQuantity(10);
        inventoryEntity.setPrice(50.0);
        inventoryEntity.setCategory("Electronics");
    }
    
    @Test
    void testCreateInventory() {
        when(inventoryRepository.findByProductId("PROD-001")).thenReturn(Optional.empty());
        when(inventoryMapper.toEntity(any(InventoryDTO.class))).thenReturn(inventoryEntity);
        when(inventoryRepository.save(any(InventoryEntity.class))).thenReturn(inventoryEntity);
        when(inventoryMapper.toDTO(any(InventoryEntity.class))).thenReturn(inventoryDTO);
        
        InventoryDTO result = inventoryService.createInventory(inventoryDTO);
        
        assertNotNull(result);
        verify(inventoryRepository, times(1)).save(any(InventoryEntity.class));
    }
    
    @Test
    void testCreateInventoryDuplicateProduct() {
        when(inventoryRepository.findByProductId("PROD-001")).thenReturn(Optional.of(inventoryEntity));
        when(inventoryMapper.toDTO(any(InventoryEntity.class))).thenReturn(inventoryDTO);
        
        assertThrows(RuntimeException.class, () -> inventoryService.createInventory(inventoryDTO));
    }
    
    @Test
    void testGetInventoryById() {
        when(inventoryRepository.findById(1L)).thenReturn(Optional.of(inventoryEntity));
        when(inventoryMapper.toDTO(any(InventoryEntity.class))).thenReturn(inventoryDTO);
        
        InventoryDTO result = inventoryService.getInventoryById(1L);
        
        assertNotNull(result);
        verify(inventoryRepository, times(1)).findById(1L);
    }
    
    @Test
    void testGetInventoryByIdNotFound() {
        when(inventoryRepository.findById(1L)).thenReturn(Optional.empty());
        
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> inventoryService.getInventoryById(1L));
        assertTrue(exception.getMessage().contains("not found"));
    }
    
    @Test
    void testGetInventoryByProductId() {
        when(inventoryRepository.findByProductId("PROD-001")).thenReturn(Optional.of(inventoryEntity));
        when(inventoryMapper.toDTO(any(InventoryEntity.class))).thenReturn(inventoryDTO);
        
        InventoryDTO result = inventoryService.getInventoryByProductId("PROD-001");
        
        assertNotNull(result);
        assertEquals("PROD-001", result.getProductId());
        verify(inventoryRepository, times(1)).findByProductId("PROD-001");
    }
    
    @Test
    void testGetAllInventory() {
        List<InventoryEntity> entities = Arrays.asList(inventoryEntity);
        when(inventoryRepository.findAll()).thenReturn(entities);
        when(inventoryMapper.toDTOList(anyList())).thenReturn(Arrays.asList(inventoryDTO));
        
        List<InventoryDTO> result = inventoryService.getAllInventory();
        
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(inventoryRepository, times(1)).findAll();
    }
    
    @Test
    void testUpdateInventory() {
        when(inventoryRepository.findById(1L)).thenReturn(Optional.of(inventoryEntity));
        when(inventoryMapper.toDTO(any(InventoryEntity.class))).thenReturn(inventoryDTO);
        when(inventoryMapper.toEntity(any(InventoryDTO.class))).thenReturn(inventoryEntity);
        when(inventoryRepository.save(any(InventoryEntity.class))).thenReturn(inventoryEntity);
        
        InventoryDTO result = inventoryService.updateInventory(1L, inventoryDTO);
        
        assertNotNull(result);
        verify(inventoryRepository, times(1)).findById(1L);
        verify(inventoryRepository, times(1)).save(any(InventoryEntity.class));
    }
    
    @Test
    void testUpdateQuantity() {
        inventoryDTO.setId(1L); // Ensure ID is set
        when(inventoryRepository.findByProductId("PROD-001")).thenReturn(Optional.of(inventoryEntity));
        when(inventoryMapper.toDTO(any(InventoryEntity.class))).thenReturn(inventoryDTO);
        when(inventoryMapper.toEntity(any(InventoryDTO.class))).thenReturn(inventoryEntity);
        when(inventoryRepository.save(any(InventoryEntity.class))).thenReturn(inventoryEntity);
        when(inventoryRepository.findById(1L)).thenReturn(Optional.of(inventoryEntity));
        
        InventoryDTO result = inventoryService.updateQuantity("PROD-001", 20);
        
        assertNotNull(result);
        assertEquals(20, result.getQuantity());
        verify(inventoryRepository, times(1)).findByProductId("PROD-001");
        verify(inventoryRepository, times(1)).findById(1L);
    }
    
    @Test
    void testDeleteInventory() {
        doNothing().when(inventoryRepository).deleteById(1L);
        
        inventoryService.deleteInventory(1L);
        
        verify(inventoryRepository, times(1)).deleteById(1L);
    }
}
