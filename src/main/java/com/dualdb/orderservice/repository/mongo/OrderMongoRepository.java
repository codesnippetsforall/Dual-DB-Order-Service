package com.dualdb.orderservice.repository.mongo;

import com.dualdb.orderservice.entity.mongo.OrderDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface OrderMongoRepository extends MongoRepository<OrderDocument, String> {
    Optional<OrderDocument> findByOrderNumber(String orderNumber);
}
