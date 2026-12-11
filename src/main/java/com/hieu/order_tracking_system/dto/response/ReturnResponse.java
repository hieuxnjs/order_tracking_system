package com.hieu.order_tracking_system.dto.response;

import com.hieu.order_tracking_system.enums.OrderStatus;
import com.hieu.order_tracking_system.enums.ReturnOriginType;
import com.hieu.order_tracking_system.enums.ReturnReason;
import com.hieu.order_tracking_system.enums.ReturnStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReturnResponse {
    private String id;
    private String orderId;
    private String orderCode;
    private OrderStatus orderStatus;
    private String userId;
    private String requesterName;
    private String requesterEmail;
    private ReturnReason reason;
    private ReturnOriginType originType;
    private ReturnStatus status;
    private BigDecimal refundAmount;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
