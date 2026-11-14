package com.hieu.order_tracking_system.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;

@Getter
@Setter
public class ShipperOrderRes implements Serializable {
    private String orderId;
    private String orderCode;
    private String trackingNumber;
    private String orderStatus;

    private String recipientName;
    private String recipientPhone;
    private String fullAddress;

    private BigDecimal grandTotal;
    private String paymentMethod;
    private String paymentStatus;

}
