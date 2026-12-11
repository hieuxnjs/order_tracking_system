package com.hieu.order_tracking_system.scheduler;

import com.hieu.order_tracking_system.entity.Notification;
import com.hieu.order_tracking_system.enums.NotificationStatus;
import com.hieu.order_tracking_system.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class NotificationProcessor {

    private final NotificationRepository notificationRepository;

    @Value("${app.notification.max-retry:3}")
    private int maxRetry;

    /**
     * Pha 1 (TX ngắn): Lấy lô PENDING và đánh dấu PROCESSING ngay để không bị gửi trùng.
     */
    @Transactional
    public List<Notification> claimPendingBatch(int batchSize) {
        LocalDateTime now = LocalDateTime.now();
        // Khôi phục bản ghi bị kẹt quá 10 phút trước khi lấy lô mới
        notificationRepository.recoverStuckProcessing(
                NotificationStatus.PROCESSING,
                NotificationStatus.PENDING,
                now.minusMinutes(10),
                now
        );

        List<Notification> dueList = notificationRepository.findDueNotifications(
                NotificationStatus.PENDING, now, PageRequest.of(0, batchSize)
        );
        if (dueList.isEmpty()) {
            return List.of();
        }

        dueList.forEach(n -> n.setNotificationStatus(NotificationStatus.PROCESSING));
        return notificationRepository.saveAll(dueList);
    }

    /**
     * Pha 3a (TX ngắn): Đánh dấu gửi thành công.
     */
    @Transactional
    public void markSent(String notificationId) {
        notificationRepository.findById(notificationId).ifPresent(n -> {
            n.setNotificationStatus(NotificationStatus.SENT);
            n.setSentAt(LocalDateTime.now());
            n.setErrorMessage(null);
            notificationRepository.save(n);
        });
    }

    /**
     * Pha 3b (TX ngắn): Xử lý lỗi & lập lịch retry theo cấp số tăng dần (2 phút, 4 phút, 6 phút...).
     */
    @Transactional
    public void markFailedOrRetry(String notificationId, String errorMessage) {
        notificationRepository.findById(notificationId).ifPresent(n -> {
            int nextRetry = n.getRetryCount() + 1;
            n.setRetryCount(nextRetry);
            n.setErrorMessage(truncateError(errorMessage));

            if (nextRetry >= maxRetry) {
                n.setNotificationStatus(NotificationStatus.FAILED);
            } else {
                n.setNotificationStatus(NotificationStatus.PENDING);
                n.setScheduledAt(LocalDateTime.now().plusMinutes(nextRetry * 2L));
            }
            notificationRepository.save(n);
        });
    }

    private String truncateError(String msg) {
        if (msg == null) {
            return "Unknown SMTP error";
        }
        return msg.length() > 1000 ? msg.substring(0, 1000) : msg;
    }
}