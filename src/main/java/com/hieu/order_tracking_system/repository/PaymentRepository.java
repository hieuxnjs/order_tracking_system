package com.hieu.order_tracking_system.repository;

import com.hieu.order_tracking_system.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, String>, JpaSpecificationExecutor<Payment> {

    Optional<Payment> findFirstByOrderIdAndDeletedFalseOrderByCreatedAtDesc(String orderId);

    boolean existsByProviderTransactionId(String providerTransactionId);

    @Query("""
            SELECT p FROM Payment p
            JOIN FETCH p.order o
            JOIN FETCH o.user
            WHERE p.id = :id
              AND p.deleted = false
            """)
    Optional<Payment> findActiveByIdWithOrder(@Param("id") String id);

    @Query("""
            SELECT p FROM Payment p
            JOIN FETCH p.order o
            JOIN FETCH o.user
            WHERE o.id = :orderId
              AND p.deleted = false
            ORDER BY p.createdAt DESC
            """)
    List<Payment> findActiveByOrderIdWithOrder(@Param("orderId") String orderId);

    @Query("""
        SELECT p FROM Payment p
        WHERE p.order.id IN :orderIds
          AND p.deleted = false
        """)
    List<Payment> findAllActiveByOrderIdIn(@Param("orderIds") Collection<String> orderIds);
}