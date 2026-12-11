package com.hieu.order_tracking_system.repository;

import com.hieu.order_tracking_system.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface OrderItemRepository extends JpaRepository<OrderItem, String> {

    @Query("""
            SELECT oi FROM OrderItem oi
            JOIN FETCH oi.order o
            JOIN FETCH o.user
            LEFT JOIN FETCH oi.productVariant pv
            LEFT JOIN FETCH pv.product
            WHERE oi.id = :id
              AND oi.deleted = false
            """)
    Optional<OrderItem> findActiveByIdWithOrderAndProduct(@Param("id") String id);
}