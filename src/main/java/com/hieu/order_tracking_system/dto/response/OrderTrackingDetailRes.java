package com.hieu.order_tracking_system.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class OrderTrackingDetailRes implements Serializable {
    // tt đơn hàng
    private String orderId;
    private String orderCode;
    private String currentStatus;
    private LocalDateTime estimatedDelivery;
    private Integer daysRemaining;
    private String shippingMethod;
    private List<OrderItemRes> items;
    private BigDecimal totalAmount;
    private ShippingAddressRes shippingAddress;
    private PaymentDetailRes payment;
    // tracking log
    private List<TrackingLogRes> trackingLogs;
    private String currentLocation;

    @Getter
    @Setter
    public static class OrderItemRes {
        private String productName;
        private String sku;
        private String variantName;
        private BigDecimal unitPrice;
        private Integer quantity;
        private String imageUrl;
    }

    @Getter
    @Setter
    public static class TrackingLogRes {
        private String status;
        private String description;
        private LocalDateTime timestamp;
        private String actorName;
    }

    @Getter
    @Setter
    public static class ShippingAddressRes {
        private String recipientName;
        private String fullAddress;
    }

    @Getter
    @Setter
    public static class PaymentDetailRes {
        private String method;
        private String maskedCardNumber;
        private String paymentStatus;
    }
}
