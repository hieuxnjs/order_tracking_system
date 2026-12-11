package com.hieu.order_tracking_system.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;

@Getter
@RequiredArgsConstructor
public enum CarrierCode {
    GHN("Giao Hàng Nhanh", new BigDecimal("25000"), new BigDecimal("5000"), 2),
    GHTK("Giao Hàng Tiết Kiệm", new BigDecimal("20000"), new BigDecimal("4000"), 3),
    VIETTEL_POST("Viettel Post", new BigDecimal("22000"), new BigDecimal("4500"), 3);

    private final String displayName;
    private final BigDecimal baseFee;         // Phí cơ bản cho <= 500g
    private final BigDecimal extraFeePer500g; // Phí cộng thêm mỗi 500g tiếp theo
    private final int estimatedDays;

    public BigDecimal calculateShippingFee(int totalWeightGram) {
        if (totalWeightGram <= 500) {
            return baseFee;
        }
        int extraBlocks = (int) Math.ceil((totalWeightGram - 500) / 500.0);
        return baseFee.add(extraFeePer500g.multiply(BigDecimal.valueOf(extraBlocks)));
    }
}
