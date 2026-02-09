package com.dualdb.orderservice.mapper;

import com.dualdb.orderservice.dto.OrderDTO;
import com.dualdb.orderservice.entity.mongo.OrderDocument;
import com.dualdb.orderservice.entity.mysql.OrderEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface OrderMapper {
    
    // MySQL mappings
    @Mapping(target = "id", source = "id")
    OrderEntity toEntity(OrderDTO dto);
    
    @Mapping(target = "id", source = "id")
    OrderDTO toDTO(OrderEntity entity);
    
    List<OrderDTO> toDTOList(List<OrderEntity> entities);
    
    // MongoDB mappings
    @Mapping(target = "id", ignore = true)
    OrderDocument toDocument(OrderDTO dto);
    
    @Mapping(target = "id", ignore = true)
    OrderDTO toDTO(OrderDocument document);
    
    // Custom default method to handle list mapping with ID conversion
    default List<OrderDTO> toDTOListFromMongo(List<OrderDocument> documents) {
        if (documents == null) {
            return null;
        }
        return documents.stream()
                .map(this::toDTO)
                .toList();
    }
    
    // Item mappings
    OrderEntity.OrderItem toEntityItem(OrderDTO.OrderItemDTO dto);
    
    OrderDTO.OrderItemDTO toDTOItem(OrderEntity.OrderItem entity);
    
    OrderDocument.OrderItem toDocumentItem(OrderDTO.OrderItemDTO dto);
    
    OrderDTO.OrderItemDTO toDTOItemFromMongo(OrderDocument.OrderItem document);
}
