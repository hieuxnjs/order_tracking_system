package com.hieu.order_tracking_system.dto.response;

import com.hieu.order_tracking_system.enums.CouponCategory;
import com.hieu.order_tracking_system.enums.DiscountType;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class CouponCheckResponse {
    private String couponId;
    private String code;
    private CouponCategory couponCategory;
    private DiscountType discountType;
    private BigDecimal estimatedDiscountAmount;
    private boolean eligible;
    private String message;
}