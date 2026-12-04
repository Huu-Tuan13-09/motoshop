package com.motoshop.repository;

import com.motoshop.model.entity.Payment;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByOrderId(Long orderId);

    @EntityGraph(attributePaths = {"order", "order.user"})
    Optional<Payment> findByTransactionRef(String transactionRef);

    @EntityGraph(attributePaths = {"order", "order.user"})
    Optional<Payment> findByProviderOrderId(String providerOrderId);

    Optional<Payment> findByIdempotencyKey(String idempotencyKey);
}
