package com.travellersfoodbox.kitchen.repository;

import com.travellersfoodbox.kitchen.entity.OrderEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface OrderRepository extends JpaRepository<OrderEntity, UUID> {

    @EntityGraph(attributePaths = "items")
    java.util.Optional<OrderEntity> findWithItemsById(UUID id);
}
