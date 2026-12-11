package com.hieu.order_tracking_system.dto.response;

import com.hieu.order_tracking_system.enums.CarrierCode;
import com.hieu.order_tracking_system.enums.OrderStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderSummaryResponse {
    private String id;
    private String orderCode;
    private String trackingNumber;
    private CarrierCode carrierCode;
    private OrderStatus orderStatus;
    private BigDecimal grandTotal;
    private String recipientName;
    private String recipientPhone;
    private String shippingProvinceCity;
    private LocalDate estimatedDeliveryDate;
    private LocalDateTime createdAt;
}