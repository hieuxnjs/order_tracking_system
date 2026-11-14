package com.hieu.order_tracking_system.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
public class OrderConfirmStatRes implements Serializable {
    private long totalOrdersToday;
    private long successfulOrdersToday;
    private long pendingOrders;
}
