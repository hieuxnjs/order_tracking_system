package com.hieu.order_tracking_system.enums;

import java.util.EnumSet;
import java.util.Set;

public enum ReturnStatus {
    REQUESTED,
    IN_TRANSIT,
    WAREHOUSE_RECEIVED,
    RESTOCKED,
    REFUNDED;

    public Set<ReturnStatus> allowedNextStatuses() {
        return switch (this) {
            case REQUESTED -> EnumSet.of(IN_TRANSIT, WAREHOUSE_RECEIVED);
            case IN_TRANSIT -> EnumSet.of(WAREHOUSE_RECEIVED);
            case WAREHOUSE_RECEIVED -> EnumSet.of(RESTOCKED, REFUNDED);
            case RESTOCKED -> EnumSet.of(REFUNDED);
            case REFUNDED -> EnumSet.noneOf(ReturnStatus.class);
        };
    }

    public boolean canTransitionTo(ReturnStatus target) {
        return target != null && allowedNextStatuses().contains(target);
    }
}