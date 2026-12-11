package com.hieu.order_tracking_system.scheduler;

import com.hieu.order_tracking_system.entity.*;
import com.hieu.order_tracking_system.enums.*;
import com.hieu.order_tracking_system.repository.*;
import com.hieu.order_tracking_system.service.CouponService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderTimeoutProcessor {

    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final ProductVariantRepository productVariantRepository;
    private final TrackingLogRepository trackingLogRepository;
    private final NotificationRepository notificationRepository;
    private final CouponService couponService;

    @Transactional
    public void cancelExpiredOrder(String orderId) {
        Order order = orderRepository.findActiveByIdWithDetails(orderId).orElse(null);
        if (order == null || order.getOrderStatus() != OrderStatus.AWAITING_PAYMENT) {
            // Đơn đã được thanh toán qua Webhook hoặc đã bị hủy ngay trước khi job chạm tới
            return;
        }
        if (order.getPaymentExpiredAt() == null || order.getPaymentExpiredAt().isAfter(LocalDateTime.now())) {
            return;
        }

        OrderStatus oldStatus = order.getOrderStatus();
        order.setOrderStatus(OrderStatus.CANCELLED);
        orderRepository.save(order);

        // 1. Đánh dấu bản ghi thanh toán Online là FAILED
        paymentRepository.findFirstByOrderIdAndDeletedFalseOrderByCreatedAtDesc(order.getId())
                .ifPresent(payment -> {
                    if (payment.getPaymentStatus() == PaymentStatus.PENDING) {
                        payment.setPaymentStatus(PaymentStatus.FAILED);
                        paymentRepository.save(payment);
                    }
                });

        // 2. Hoàn tồn kho bằng Pessimistic Lock (sắp xếp ID để chống Deadlock)
        restoreInventory(order);

        // 3. Hoàn lượt sử dụng Coupon (Optimistic Lock + Spring Retry)
        if (order.getDiscountCoupon() != null) {
            couponService.releaseCouponUsageWithRetry(order.getDiscountCoupon().getId());
        }
        if (order.getFreeshipCoupon() != null) {
            couponService.releaseCouponUsageWithRetry(order.getFreeshipCoupon().getId());
        }

        // 4. Ghi TrackingLog tự động (actor = null -> hiển thị "Hệ thống")
        String reason = "Đơn hàng tự động hủy do quá thời hạn thanh toán trực tuyến";
        TrackingLog trackingLog = TrackingLog.builder()
                .order(order)
                .actor(null)
                .oldStatus(oldStatus)
                .newStatus(OrderStatus.CANCELLED)
                .location("Hệ thống")
                .description(reason)
                .build();
        trackingLogRepository.save(trackingLog);

        // 5. Đẩy thông báo hủy đơn vào hàng đợi Email
        Notification notification = Notification.builder()
                .order(order)
                .user(order.getUser())
                .recipient(order.getUser().getEmail())
                .notificationType(NotificationType.ORDER_STATUS)
                .title("[Order Tracking] Đơn hàng " + order.getOrderCode() + " đã tự động hủy")
                .content(String.format(
                        "Xin chào %s,\n\nĐơn hàng %s đã bị tự động hủy do quá thời hạn thanh toán trực tuyến.\nNếu bạn vẫn muốn mua sản phẩm, vui lòng đặt lại đơn hàng mới trên hệ thống.",
                        order.getRecipientName(),
                        order.getOrderCode()
                ))
                .notificationStatus(NotificationStatus.PENDING)
                .scheduledAt(LocalDateTime.now())
                .build();
        notificationRepository.save(notification);

        log.info("Auto-cancelled expired online orderCode={} (id={})", order.getOrderCode(), order.getId());
    }

    private void restoreInventory(Order order) {
        Map<String, Integer> qtyByVariantId = order.getItems().stream()
                .filter(item -> item.getProductVariant() != null)
                .collect(Collectors.groupingBy(
                        item -> item.getProductVariant().getId(),
                        Collectors.summingInt(OrderItem::getQuantity)
                ));

        if (qtyByVariantId.isEmpty()) {
            return;
        }

        List<String> sortedIds = qtyByVariantId.keySet().stream().sorted().toList();
        List<ProductVariant> lockedVariants = productVariantRepository.findAllByIdInForUpdate(sortedIds);

        for (ProductVariant variant : lockedVariants) {
            variant.setQuantityInStock(variant.getQuantityInStock() + qtyByVariantId.getOrDefault(variant.getId(), 0));
        }
        productVariantRepository.saveAll(lockedVariants);
    }
}
