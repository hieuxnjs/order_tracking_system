package com.hieu.order_tracking_system.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ReturnRes implements Serializable {

    private String returnId;
    private String orderId;
    private String orderCode;
    private String userId;
    private String customerName;
    private String reason;
    private String originType;
    private String status;
    private BigDecimal refundAmount;
    private String notes;
    private LocalDateTime createdAt;
}
