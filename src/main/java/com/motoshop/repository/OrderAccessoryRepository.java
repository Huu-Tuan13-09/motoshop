package com.motoshop.repository;

import com.motoshop.model.entity.OrderAccessory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderAccessoryRepository extends JpaRepository<OrderAccessory, Long> {
}
