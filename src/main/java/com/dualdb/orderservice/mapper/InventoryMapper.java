package com.dualdb.orderservice.mapper;

import com.dualdb.orderservice.dto.InventoryDTO;
import com.dualdb.orderservice.entity.mongo.InventoryDocument;
import com.dualdb.orderservice.entity.mysql.InventoryEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface InventoryMapper {
    
    // MySQL mappings
    @Mapping(target = "id", source = "id")
    InventoryEntity toEntity(InventoryDTO dto);
    
    @Mapping(target = "id", source = "id")
    InventoryDTO toDTO(InventoryEntity entity);
    
    List<InventoryDTO> toDTOList(List<InventoryEntity> entities);
    
    // MongoDB mappings
    @Mapping(target = "id", ignore = true)
    InventoryDocument toDocument(InventoryDTO dto);
    
    @Mapping(target = "id", ignore = true)
    InventoryDTO toDTO(InventoryDocument document);
    
    // Custom default method to handle list mapping with ID conversion
    default List<InventoryDTO> toDTOListFromMongo(List<InventoryDocument> documents) {
        if (documents == null) {
            return null;
        }
        return documents.stream()
                .map(this::toDTO)
                .toList();
    }
}
