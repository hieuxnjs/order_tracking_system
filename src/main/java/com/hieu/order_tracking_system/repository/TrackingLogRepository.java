// repository/TrackingLogRepository.java
package com.hieu.order_tracking_system.repository;

import com.hieu.order_tracking_system.entity.TrackingLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TrackingLogRepository extends JpaRepository<TrackingLog, String> {

    @Query("""
            SELECT tl FROM TrackingLog tl
            LEFT JOIN FETCH tl.actor
            WHERE tl.order.id = :orderId
              AND tl.deleted = false
            ORDER BY tl.createdAt ASC
            """)
    List<TrackingLog> findActiveByOrderIdWithActor(@Param("orderId") String orderId);
}