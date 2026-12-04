package com.motoshop.repository;

import com.motoshop.model.entity.Order;
import com.motoshop.model.enums.OrderStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {
    @EntityGraph(attributePaths = {"user", "items", "items.variant", "items.variant.vehicle"})
    List<Order> findByUserIdOrderByCreatedAtDesc(Long userId);

    @EntityGraph(attributePaths = {"user", "items", "items.variant", "items.variant.vehicle"})
    List<Order> findByStatusOrderByCreatedAtDesc(OrderStatus status);

    @Query("SELECT o.id FROM Order o WHERE o.user.id = :userId AND (:cursor IS NULL OR o.id < :cursor) ORDER BY o.id DESC")
    List<Long> findUserCursorIds(@Param("userId") Long userId, @Param("cursor") Long cursor, Pageable pageable);

    @Query("SELECT o.id FROM Order o WHERE (:status IS NULL OR o.status = :status) AND (:cursor IS NULL OR o.id < :cursor) ORDER BY o.id DESC")
    List<Long> findAdminCursorIds(@Param("status") OrderStatus status, @Param("cursor") Long cursor, Pageable pageable);

    @EntityGraph(attributePaths = {"user", "items", "items.variant", "items.variant.vehicle"})
    List<Order> findAllByIdInOrderByIdDesc(List<Long> ids);

    @EntityGraph(attributePaths = {"user", "promotion", "insurance", "items", "items.variant", "items.variant.vehicle"})
    Optional<Order> findWithDetailsById(Long id);

    @EntityGraph(attributePaths = {"user"})
    @Query("SELECT o FROM Order o ORDER BY o.createdAt DESC, o.id DESC")
    List<Order> findAllWithUserForReport();

    boolean existsByPromotionId(Long promotionId);
}
