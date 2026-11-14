package com.hieu.order_tracking_system.entity;

import com.hieu.order_tracking_system.enums.CouponCategory;
import com.hieu.order_tracking_system.enums.DiscountType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "coupons")
public class Coupon extends BaseEntity{
    @Column(name = "code", nullable = false, unique = true, length = 100)
    private String code;

    @Enumerated(EnumType.STRING)
    @Column(name = "discount_type", nullable = false, length = 50)
    private DiscountType discountType; // Cần tạo Enum DiscountType (PERCENT, FIXED)

    @Enumerated(EnumType.STRING)
    @Column(name = "coupon_category", nullable = false, length = 50)
    private CouponCategory couponCategory; // Cần tạo Enum CouponCategory (DISCOUNT, FREESHIP)

    @Column(name = "discount_value", nullable = false, precision = 15, scale = 2)
    private BigDecimal discountValue;

    @Column(name = "min_order_value", precision = 15, scale = 2)
    private BigDecimal minOrderValue;

    @Column(name = "max_usage")
    private Integer maxUsage;

    @Column(name = "used_count")
    private Integer usedCount = 0;

    @Column(name = "expired_at")
    private LocalDateTime expiredAt;
}
