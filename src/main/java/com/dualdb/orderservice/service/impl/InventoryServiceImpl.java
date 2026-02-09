package com.dualdb.orderservice.service.impl;

import com.dualdb.orderservice.dto.InventoryDTO;
import com.dualdb.orderservice.entity.mongo.InventoryDocument;
import com.dualdb.orderservice.entity.mysql.InventoryEntity;
import com.dualdb.orderservice.mapper.InventoryMapper;
import com.dualdb.orderservice.repository.mongo.InventoryMongoRepository;
import com.dualdb.orderservice.repository.mysql.InventoryRepository;
import com.dualdb.orderservice.service.InventoryService;
import com.dualdb.orderservice.util.MongoIdConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class InventoryServiceImpl implements InventoryService {
    
    private InventoryRepository inventoryRepository;
    private InventoryMongoRepository inventoryMongoRepository;
    private final InventoryMapper inventoryMapper;
    
    @Value("${app.database}")
    private String databaseType;
    
    @Autowired(required = false)
    public void setInventoryRepository(InventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }
    
    @Autowired(required = false)
    public void setInventoryMongoRepository(InventoryMongoRepository inventoryMongoRepository) {
        this.inventoryMongoRepository = inventoryMongoRepository;
    }
    
    public InventoryServiceImpl(InventoryMapper inventoryMapper) {
        this.inventoryMapper = inventoryMapper;
    }
    
    @Override
    @Transactional
    public InventoryDTO createInventory(InventoryDTO inventoryDTO) {
        // Check if product already exists
        try {
            InventoryDTO existing = getInventoryByProductId(inventoryDTO.getProductId());
            throw new RuntimeException("Product with ID " + inventoryDTO.getProductId() + " already exists");
        } catch (RuntimeException e) {
            if (!e.getMessage().contains("not found")) {
                throw e;
            }
        }
        
        inventoryDTO.setCreatedAt(LocalDateTime.now());
        inventoryDTO.setUpdatedAt(LocalDateTime.now());
        
        if ("mysql".equals(databaseType)) {
            if (inventoryRepository == null) {
                throw new RuntimeException("MySQL repository is not available. Please check database configuration.");
            }
            InventoryEntity entity = inventoryMapper.toEntity(inventoryDTO);
            InventoryEntity saved = inventoryRepository.save(entity);
            return inventoryMapper.toDTO(saved);
        } else {
            if (inventoryMongoRepository == null) {
                throw new RuntimeException("MongoDB repository is not available. Please check database configuration.");
            }
            InventoryDocument document = inventoryMapper.toDocument(inventoryDTO);
            InventoryDocument saved = inventoryMongoRepository.save(document);
            InventoryDTO result = inventoryMapper.toDTO(saved);
            result.setId(MongoIdConverter.toLong(saved.getId()));
            return result;
        }
    }
    
    @Override
    public InventoryDTO getInventoryById(Long id) {
        if ("mysql".equals(databaseType)) {
            if (inventoryRepository == null) {
                throw new RuntimeException("MySQL repository is not available. Please check database configuration.");
            }
            InventoryEntity entity = inventoryRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Inventory not found with id: " + id));
            return inventoryMapper.toDTO(entity);
        } else {
            if (inventoryMongoRepository == null) {
                throw new RuntimeException("MongoDB repository is not available. Please check database configuration.");
            }
            // For MongoDB, find by converting ID to string and searching all documents
            List<InventoryDocument> allDocs = inventoryMongoRepository.findAll();
            InventoryDocument document = allDocs.stream()
                    .filter(doc -> MongoIdConverter.toLong(doc.getId()).equals(id))
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("Inventory not found with id: " + id));
            InventoryDTO dto = inventoryMapper.toDTO(document);
            dto.setId(MongoIdConverter.toLong(document.getId()));
            return dto;
        }
    }
    
    @Override
    public InventoryDTO getInventoryByProductId(String productId) {
        if ("mysql".equals(databaseType)) {
            if (inventoryRepository == null) {
                throw new RuntimeException("MySQL repository is not available. Please check database configuration.");
            }
            InventoryEntity entity = inventoryRepository.findByProductId(productId)
                    .orElseThrow(() -> new RuntimeException("Inventory not found with product ID: " + productId));
            return inventoryMapper.toDTO(entity);
        } else {
            if (inventoryMongoRepository == null) {
                throw new RuntimeException("MongoDB repository is not available. Please check database configuration.");
            }
            InventoryDocument document = inventoryMongoRepository.findByProductId(productId)
                    .orElseThrow(() -> new RuntimeException("Inventory not found with product ID: " + productId));
            InventoryDTO dto = inventoryMapper.toDTO(document);
            dto.setId(MongoIdConverter.toLong(document.getId()));
            return dto;
        }
    }
    
    @Override
    public List<InventoryDTO> getAllInventory() {
        if ("mysql".equals(databaseType)) {
            if (inventoryRepository == null) {
                throw new RuntimeException("MySQL repository is not available. Please check database configuration.");
            }
            return inventoryMapper.toDTOList(inventoryRepository.findAll());
        } else {
            if (inventoryMongoRepository == null) {
                throw new RuntimeException("MongoDB repository is not available. Please check database configuration.");
            }
            List<InventoryDocument> documents = inventoryMongoRepository.findAll();
            return documents.stream()
                    .map(doc -> {
                        InventoryDTO dto = inventoryMapper.toDTO(doc);
                        dto.setId(MongoIdConverter.toLong(doc.getId()));
                        return dto;
                    })
                    .toList();
        }
    }
    
    @Override
    @Transactional
    public InventoryDTO updateInventory(Long id, InventoryDTO inventoryDTO) {
        InventoryDTO existing = getInventoryById(id);
        
        inventoryDTO.setId(existing.getId());
        inventoryDTO.setProductId(existing.getProductId());
        inventoryDTO.setCreatedAt(existing.getCreatedAt());
        inventoryDTO.setUpdatedAt(LocalDateTime.now());
        
        if ("mysql".equals(databaseType)) {
            if (inventoryRepository == null) {
                throw new RuntimeException("MySQL repository is not available. Please check database configuration.");
            }
            InventoryEntity entity = inventoryMapper.toEntity(inventoryDTO);
            InventoryEntity saved = inventoryRepository.save(entity);
            return inventoryMapper.toDTO(saved);
        } else {
            if (inventoryMongoRepository == null) {
                throw new RuntimeException("MongoDB repository is not available. Please check database configuration.");
            }
            // For MongoDB, find existing document by productId since we can't reliably convert Long to ObjectId
            InventoryDocument existingDoc = inventoryMongoRepository.findByProductId(inventoryDTO.getProductId())
                    .orElseThrow(() -> new RuntimeException("Inventory not found"));
            InventoryDocument document = inventoryMapper.toDocument(inventoryDTO);
            document.setId(existingDoc.getId());
            InventoryDocument saved = inventoryMongoRepository.save(document);
            InventoryDTO result = inventoryMapper.toDTO(saved);
            result.setId(MongoIdConverter.toLong(saved.getId()));
            return result;
        }
    }
    
    @Override
    @Transactional
    public void deleteInventory(Long id) {
        if ("mysql".equals(databaseType)) {
            if (inventoryRepository == null) {
                throw new RuntimeException("MySQL repository is not available. Please check database configuration.");
            }
            inventoryRepository.deleteById(id);
        } else {
            if (inventoryMongoRepository == null) {
                throw new RuntimeException("MongoDB repository is not available. Please check database configuration.");
            }
            // For MongoDB, find document and delete by its ObjectId
            List<InventoryDocument> allDocs = inventoryMongoRepository.findAll();
            InventoryDocument document = allDocs.stream()
                    .filter(doc -> MongoIdConverter.toLong(doc.getId()).equals(id))
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("Inventory not found with id: " + id));
            inventoryMongoRepository.deleteById(document.getId());
        }
    }
    
    @Override
    @Transactional
    public InventoryDTO updateQuantity(String productId, Integer quantity) {
        InventoryDTO inventory = getInventoryByProductId(productId);
        inventory.setQuantity(quantity);
        return updateInventory(inventory.getId(), inventory);
    }
}
