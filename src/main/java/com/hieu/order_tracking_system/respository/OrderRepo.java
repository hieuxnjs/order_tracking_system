package com.hieu.order_tracking_system.respository;

import com.hieu.order_tracking_system.entity.OrderEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Optional;

@Repository
public interface OrderRepo extends JpaRepository<OrderEntity,String> {

    @Query("SELECT o FROM OrderEntity o " +
            "JOIN FETCH o.user u " +
            "LEFT JOIN FETCH o.payments p " +
            "WHERE o.id = :orderId")
    Optional<OrderEntity> findByIdWithDetails(@Param("orderId") String orderId);

    @Query(value = "SELECT o FROM OrderEntity o " +
            "JOIN FETCH o.user u " +
            "LEFT JOIN FETCH o.carrier c",
            countQuery = "SELECT COUNT(o) FROM OrderEntity o")
    Page<OrderEntity> findAllOrdersForAdmin(Pageable pageable);

    @Query("SELECT o FROM OrderEntity o " +
            "JOIN FETCH o.user u " +
            "LEFT JOIN FETCH o.carrier c")
    Slice<OrderEntity> findAllOrdersForExport(Pageable pageable);

    // thống kê
    @Query("SELECT SUM(o.grandTotal) FROM OrderEntity o")
    BigDecimal sumTotalRevenue();
    @Query("SELECT COUNT(o) FROM OrderEntity o WHERE o.orderStatus = 'PENDING'")
    long countPendingOrders();
    @Query("SELECT COUNT(o) FROM OrderEntity o WHERE o.orderStatus = 'SHIPPING'")
    long countShippingOrders();
    @Query("SELECT COUNT(o) FROM OrderEntity o WHERE o.orderStatus = 'FAILED'") // Hoặc CANCELLED tùy logic của bạn
    long countFailedOrders();

    // Phân trang danh sách pending
    @Query(value = "SELECT o FROM OrderEntity o " +
                   "JOIN FETCH o.user u " +
                   "WHERE o.orderStatus = 'PENDING' AND o.deleted = false",
            countQuery = "SELECT COUNT(o) FROM OrderEntity o WHERE o.orderStatus = 'PENDING' AND o.deleted = false")
    Page<OrderEntity> findPendingOrders(Pageable pageable);

    // Thống kê theo ngày
    @Query("SELECT COUNT(o) FROM OrderEntity o WHERE o.deleted = false AND o.createdAt >= :startOfDay")
    long countOrdersToday(@Param("startOfDay") java.time.LocalDateTime startOfDay);

    // Thống kê đã xác nhận theo ngày
    @Query("SELECT COUNT(o) FROM OrderEntity o WHERE o.deleted = false AND o.orderStatus = 'CONFIRMED' AND o.createdAt >= :startOfDay")
    long countSuccessfulOrdersToday(@Param("startOfDay") java.time.LocalDateTime startOfDay);

    @Query("SELECT o FROM OrderEntity o LEFT JOIN FETCH o.payments p WHERE (o.orderCode = :code OR o.trackingNumber = :code) AND o.deleted = false")
    Optional<OrderEntity> findByOrderCodeOrTrackingNumber(@Param("code") String code);
}
