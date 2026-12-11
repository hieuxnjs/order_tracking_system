package com.hieu.order_tracking_system.repository;

import com.hieu.order_tracking_system.entity.Notification;
import com.hieu.order_tracking_system.enums.NotificationStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, String> {

    // Lấy lô thông báo đến hạn gửi (tận dụng idx_notifications_poll)
    @Query("""
            SELECT n FROM Notification n
            WHERE n.notificationStatus = :status
              AND n.deleted = false
              AND (n.scheduledAt IS NULL OR n.scheduledAt <= :now)
            ORDER BY n.createdAt ASC
            """)
    List<Notification> findDueNotifications(@Param("status") NotificationStatus status,
                                            @Param("now") LocalDateTime now,
                                            Pageable pageable);

    // Khôi phục bản ghi bị treo ở PROCESSING (nếu server tắt đột ngột khi đang gửi mail)
    @Modifying
    @Query("""
            UPDATE Notification n
            SET n.notificationStatus = :pendingStatus,
                n.updatedAt = :now
            WHERE n.notificationStatus = :processingStatus
              AND n.updatedAt < :stuckBefore
              AND n.deleted = false
            """)
    int recoverStuckProcessing(@Param("processingStatus") NotificationStatus processingStatus,
                               @Param("pendingStatus") NotificationStatus pendingStatus,
                               @Param("stuckBefore") LocalDateTime stuckBefore,
                               @Param("now") LocalDateTime now);
}