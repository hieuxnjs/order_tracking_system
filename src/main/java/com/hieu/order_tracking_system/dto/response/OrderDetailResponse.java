package com.hieu.order_tracking_system.dto.response;

import com.hieu.order_tracking_system.enums.CarrierCode;
import com.hieu.order_tracking_system.enums.OrderStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderDetailResponse {
    private String id;
    private String orderCode;
    private String userId;
    private String customerEmail;
    private String trackingNumber;
    private CarrierCode carrierCode;
    private String carrierName;
    private OrderStatus orderStatus;

    private String discountCouponCode;
    private String freeshipCouponCode;

    private BigDecimal subtotal;
    private BigDecimal discountAmount;
    private BigDecimal shippingFee;
    private BigDecimal shippingDiscountAmount;
    private BigDecimal grandTotal;

    private String recipientName;
    private String recipientPhone;
    private String shippingProvinceCity;
    private String shippingWardCommune;
    private String shippingDetail;
    private String note;

    private LocalDate estimatedDeliveryDate;
    private LocalDateTime paymentExpiredAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private List<OrderItemResponse> items;
    private PaymentResponse payment;
    private List<TrackingLogResponse> trackingLogs;
}