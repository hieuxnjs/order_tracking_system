package com.hieu.order_tracking_system.scheduler;

import com.hieu.order_tracking_system.entity.Notification;
import com.hieu.order_tracking_system.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationScheduler {

    private static final int BATCH_SIZE = 20;

    private final NotificationProcessor notificationProcessor;
    private final EmailService emailService;

    @Scheduled(fixedDelayString = "${app.notification.poll-fixed-delay-ms:15000}")
    public void processPendingNotifications() {
        List<Notification> claimedBatch = notificationProcessor.claimPendingBatch(BATCH_SIZE);
        if (claimedBatch.isEmpty()) {
            return;
        }

        log.info("Claimed {} pending email notification(s) to send", claimedBatch.size());

        // Pha 2 (KHÔNG mở DB Transaction): Gọi Gmail SMTP cho từng thông báo
        for (Notification notification : claimedBatch) {
            try {
                emailService.sendEmail(
                        notification.getRecipient(),
                        notification.getTitle(),
                        notification.getContent()
                );
                notificationProcessor.markSent(notification.getId());
                log.info("Sent email notification id={} to={}", notification.getId(), notification.getRecipient());
            } catch (Exception ex) {
                log.error("Failed to send email notification id={} to={}: {}",
                        notification.getId(), notification.getRecipient(), ex.getMessage());
                notificationProcessor.markFailedOrRetry(notification.getId(), ex.getMessage());
            }
        }
    }
}
