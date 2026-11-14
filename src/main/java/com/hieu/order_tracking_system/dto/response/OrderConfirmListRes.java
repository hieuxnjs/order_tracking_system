package com.hieu.order_tracking_system.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class OrderConfirmListRes implements Serializable {
    private String orderId;
    private String orderCode;
    private LocalDateTime createdAt;
    private BigDecimal grandTotal;
    private String customerName;
    private String fullAddress;
    private String paymentMethod;
    private String paymentStatus;
    private boolean isStockSufficient;
    private List<OrderItemConfirmRes> items;

    @Getter
    @Setter
    public static class OrderItemConfirmRes {
        private String productName;
        private String variantName;
        private BigDecimal unitPrice;
        private Integer quantityOrdered;
        private Integer currentStock;
        private boolean isEnough;
    }
}
