package com.hieu.order_tracking_system.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;

@Getter
@Setter
public class OrderDashboardStatRes implements Serializable {
    private BigDecimal totalRevenue;
    private long totalOrders;
    private long pendingOrders;
    private long shippingOrders;
    private long failedOrders;
}
