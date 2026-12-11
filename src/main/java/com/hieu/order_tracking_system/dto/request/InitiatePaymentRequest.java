package com.hieu.order_tracking_system.dto.request;

import com.hieu.order_tracking_system.enums.PaymentProvider;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InitiatePaymentRequest {

    // Tùy chọn: cho phép khách đổi cổng thanh toán (VNPAY / MOMO / STRIPE) trước khi thanh toán
    private PaymentProvider paymentProvider;
}
