package com.hieu.order_tracking_system.repository;

import com.hieu.order_tracking_system.entity.Order;
import com.hieu.order_tracking_system.enums.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, String>, JpaSpecificationExecutor<Order> {

    @Query("""
            SELECT DISTINCT o FROM Order o
            JOIN FETCH o.user
            LEFT JOIN FETCH o.items
            LEFT JOIN FETCH o.discountCoupon
            LEFT JOIN FETCH o.freeshipCoupon
            WHERE o.id = :id
              AND o.deleted = false
            """)
    Optional<Order> findActiveByIdWithDetails(@Param("id") String id);

    @Query("""
            SELECT DISTINCT o FROM Order o
            JOIN FETCH o.user
            LEFT JOIN FETCH o.items
            LEFT JOIN FETCH o.discountCoupon
            LEFT JOIN FETCH o.freeshipCoupon
            WHERE o.trackingNumber = :trackingNumber
              AND o.deleted = false
            """)
    Optional<Order> findActiveByTrackingNumberWithDetails(@Param("trackingNumber") String trackingNumber);

    @Query("""
            SELECT DISTINCT o FROM Order o
            JOIN FETCH o.user
            LEFT JOIN FETCH o.items
            WHERE o.orderCode = :orderCode
              AND o.deleted = false
            """)
    Optional<Order> findActiveByOrderCodeWithDetails(@Param("orderCode") String orderCode);

    Page<Order> findAllByUserIdAndDeletedFalse(String userId, Pageable pageable);

    Page<Order> findAllByUserIdAndOrderStatusAndDeletedFalse(String userId, OrderStatus status, Pageable pageable);

    // Dùng cho Schedule Job tự hủy đơn ONLINE quá hạn thanh toán ở Phần 5
    @Query("""
            SELECT o FROM Order o
            LEFT JOIN FETCH o.items
            WHERE o.orderStatus = :status
              AND o.paymentExpiredAt IS NOT NULL
              AND o.paymentExpiredAt < :now
              AND o.deleted = false
            """)
    List<Order> findExpiredAwaitingPaymentOrders(@Param("status") OrderStatus status,
                                                 @Param("now") LocalDateTime now);

    @Query("""
        SELECT o.id FROM Order o
        WHERE o.orderStatus = :status
          AND o.paymentExpiredAt IS NOT NULL
          AND o.paymentExpiredAt < :now
          AND o.deleted = false
        ORDER BY o.paymentExpiredAt ASC
        """)
    List<String> findExpiredOrderIds(@Param("status") OrderStatus status,
                                     @Param("now") LocalDateTime now,
                                     Pageable pageable);
}