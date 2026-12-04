package com.motoshop.repository;

import com.motoshop.model.entity.Promotion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface PromotionRepository extends JpaRepository<Promotion, Long> {
    Optional<Promotion> findByCodeIgnoreCase(String code);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("UPDATE Promotion p SET p.usedCount = p.usedCount + 1 WHERE p.id = :id AND (p.maxUses IS NULL OR p.usedCount < p.maxUses)")
    int incrementUsageIfAvailable(@Param("id") Long id);
}
