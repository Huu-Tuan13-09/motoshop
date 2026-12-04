package com.motoshop.repository;

import com.motoshop.model.entity.OrderItem;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    @EntityGraph(attributePaths = {"order", "variant", "variant.vehicle", "variant.vehicle.brand"})
    @Query("SELECT oi FROM OrderItem oi")
    List<OrderItem> findAllWithDetailsForReport();
}
