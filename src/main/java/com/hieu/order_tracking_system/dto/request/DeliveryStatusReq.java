package com.hieu.order_tracking_system.dto.request;

import com.hieu.order_tracking_system.enums.OrderStatus;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
public class DeliveryStatusReq implements Serializable {
    private OrderStatus status;
    private String location;
    private String reason;
}
