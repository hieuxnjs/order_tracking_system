package com.hieu.order_tracking_system.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum StockStatus {
    IN_STOCK("Còn hàng"),
    LOW_STOCK("Sắp hết"),
    OUT_OF_STOCK("Hết hàng");

    public static final int LOW_STOCK_THRESHOLD = 5;

    private final String label;

    public static StockStatus fromStock(Integer quantityInStock, boolean isActive) {
        if (!isActive || quantityInStock == null || quantityInStock <= 0) {
            return OUT_OF_STOCK;
        }
        if (quantityInStock <= LOW_STOCK_THRESHOLD) {
            return LOW_STOCK;
        }
        return IN_STOCK;
    }
}