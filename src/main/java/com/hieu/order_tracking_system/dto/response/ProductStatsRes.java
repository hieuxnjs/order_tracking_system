package com.hieu.order_tracking_system.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;

@Getter
@Setter
public class ProductStatsRes implements Serializable {
    private BigDecimal totalInventoryValue;
    private long totalVariants;
    private long lowStockVariants;
}
