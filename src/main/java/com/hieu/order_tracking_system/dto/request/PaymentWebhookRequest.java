package com.hieu.order_tracking_system.dto.request;

import com.hieu.order_tracking_system.enums.PaymentProvider;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PaymentWebhookRequest {

    @NotBlank(message = "Mã đơn hàng không được để trống")
    private String orderCode;

    @NotBlank(message = "Mã giao dịch từ cổng thanh toán không được để trống")
    private String providerTransactionId;

    @NotNull(message = "Cổng thanh toán không được để trống")
    private PaymentProvider paymentProvider;

    @NotNull(message = "Kết quả thanh toán (success) không được để trống")
    private Boolean success;

    private String rawPayload;
}
