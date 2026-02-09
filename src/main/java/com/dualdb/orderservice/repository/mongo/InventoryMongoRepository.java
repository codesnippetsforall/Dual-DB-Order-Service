package com.dualdb.orderservice.repository.mongo;

import com.dualdb.orderservice.entity.mongo.InventoryDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface InventoryMongoRepository extends MongoRepository<InventoryDocument, String> {
    Optional<InventoryDocument> findByProductId(String productId);
}
