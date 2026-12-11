package com.hieu.order_tracking_system.enums;

import java.util.EnumSet;
import java.util.Set;

public enum OrderStatus {
    AWAITING_PAYMENT,
    PENDING,
    CONFIRMED,
    PICKING,
    SHIPPING,
    DELIVERED,
    FAILED,
    REATTEMPT,
    RETURNING,
    RETURNED,
    CANCELLED;

    public Set<OrderStatus> allowedNextStatuses() {
        return switch (this) {
            case AWAITING_PAYMENT -> EnumSet.of(PENDING, CANCELLED);
            case PENDING -> EnumSet.of(CONFIRMED, CANCELLED);
            case CONFIRMED -> EnumSet.of(PICKING, CANCELLED);
            case PICKING -> EnumSet.of(SHIPPING);
            case SHIPPING -> EnumSet.of(DELIVERED, FAILED);
            case FAILED -> EnumSet.of(REATTEMPT, RETURNING);
            case REATTEMPT -> EnumSet.of(SHIPPING, DELIVERED, FAILED, RETURNING);
            case RETURNING -> EnumSet.of(RETURNED);
            case DELIVERED, RETURNED, CANCELLED -> EnumSet.noneOf(OrderStatus.class);
        };
    }

    public boolean canTransitionTo(OrderStatus target) {
        return target != null && allowedNextStatuses().contains(target);
    }
}