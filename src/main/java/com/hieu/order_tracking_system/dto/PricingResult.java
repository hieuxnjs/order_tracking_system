package com.hieu.order_tracking_system.dto;

import com.hieu.order_tracking_system.entity.Coupon;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;

@Getter
@Setter
public class PricingResult implements Serializable {
    private BigDecimal subtotal = BigDecimal.ZERO;
    private BigDecimal discountAmount = BigDecimal.ZERO;
    private BigDecimal shippingFee = BigDecimal.ZERO;
    private BigDecimal grandTotal = BigDecimal.ZERO;

    private Coupon usedDiscountCoupon;
    private Coupon usedFreeshipCoupon;
}
