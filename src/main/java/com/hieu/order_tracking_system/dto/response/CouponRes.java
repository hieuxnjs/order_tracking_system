package com.hieu.order_tracking_system.dto.response;

import com.hieu.order_tracking_system.enums.CouponCategory;
import com.hieu.order_tracking_system.enums.DiscountType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CouponRes implements Serializable {
    private String id;
    private String code;
    private DiscountType discountType;
    private CouponCategory couponCategory;
    private BigDecimal discountValue;
    private BigDecimal minOrderValue;
    private Boolean isEligible;
    private String ineligibilityReason;
}
