package com.dualdb.orderservice.repository.mysql;

import com.dualdb.orderservice.entity.mysql.InventoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface InventoryRepository extends JpaRepository<InventoryEntity, Long> {
    Optional<InventoryEntity> findByProductId(String productId);
}
