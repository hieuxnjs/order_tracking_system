package com.hieu.order_tracking_system.dto.response;

import com.hieu.order_tracking_system.enums.OrderStatus;
import com.hieu.order_tracking_system.enums.PaymentMethod;
import com.hieu.order_tracking_system.enums.PaymentProvider;
import com.hieu.order_tracking_system.enums.PaymentStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentDetailResponse {
    private String id;
    private String orderId;
    private String orderCode;
    private OrderStatus orderStatus;
    private String customerEmail;
    private String customerName;
    private String providerTransactionId;
    private PaymentProvider paymentProvider;
    private BigDecimal amount;
    private PaymentMethod paymentMethod;
    private PaymentStatus paymentStatus;
    private LocalDateTime paidAt;
    private String rawWebhookPayload;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}