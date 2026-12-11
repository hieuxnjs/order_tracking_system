package com.hieu.order_tracking_system.dto.response;

import com.hieu.order_tracking_system.enums.PaymentProvider;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
public class PaymentInitiateResponse {
    private String paymentId;
    private String orderId;
    private String orderCode;
    private PaymentProvider paymentProvider;
    private BigDecimal amount;
    private String paymentUrl;       // URL mô phỏng cổng thanh toán VNPay / MoMo / Stripe
    private LocalDateTime expiredAt;
}
