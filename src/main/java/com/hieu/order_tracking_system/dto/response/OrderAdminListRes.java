package com.hieu.order_tracking_system.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class OrderAdminListRes implements Serializable {
    private String orderId;
    private String orderCode;
    private String customerName;
    private LocalDateTime createdDate;
    private BigDecimal amount;
    private String status;
    private String assignedCarrier;
}
