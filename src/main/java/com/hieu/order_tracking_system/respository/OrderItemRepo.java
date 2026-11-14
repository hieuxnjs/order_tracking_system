package com.hieu.order_tracking_system.respository;

import com.hieu.order_tracking_system.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderItemRepo extends JpaRepository<OrderItem, String> {

    @Query("SELECT oi FROM OrderItem oi WHERE oi.order.id = :orderId")
    List<OrderItem> findByOrderId(@Param("orderId") String orderId);

    @Query("SELECT oi FROM OrderItem oi " +
            "LEFT JOIN FETCH oi.productVariant pv " +
            "LEFT JOIN FETCH pv.inventory i " +
            "WHERE oi.order.id = :orderId AND oi.deleted = false")
    List<OrderItem> findByOrderIdWithInventory(@Param("orderId") String orderId);
}
