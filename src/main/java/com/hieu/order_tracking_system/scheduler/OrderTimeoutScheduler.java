package com.hieu.order_tracking_system.scheduler;

import com.hieu.order_tracking_system.enums.OrderStatus;
import com.hieu.order_tracking_system.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderTimeoutScheduler {

    private static final int BATCH_SIZE = 50;

    private final OrderRepository orderRepository;
    private final OrderTimeoutProcessor orderTimeoutProcessor;

    // Chạy mỗi 1 phút sau khi lần trước kết thúc
    @Scheduled(fixedDelay = 60000)
    public void cancelExpiredOnlineOrders() {
        List<String> expiredOrderIds = orderRepository.findExpiredOrderIds(
                OrderStatus.AWAITING_PAYMENT,
                LocalDateTime.now(),
                PageRequest.of(0, BATCH_SIZE)
        );

        if (expiredOrderIds.isEmpty()) {
            return;
        }

        log.info("Found {} expired AWAITING_PAYMENT order(s) to cancel", expiredOrderIds.size());
        for (String orderId : expiredOrderIds) {
            try {
                orderTimeoutProcessor.cancelExpiredOrder(orderId);
            } catch (Exception ex) {
                log.error("Failed to auto-cancel expired order id={}: {}", orderId, ex.getMessage(), ex);
            }
        }
    }
}