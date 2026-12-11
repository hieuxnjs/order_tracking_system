package com.hieu.order_tracking_system.dto.response;

import com.hieu.order_tracking_system.enums.CouponCategory;
import com.hieu.order_tracking_system.enums.DiscountType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CouponResponse {
    private String id;
    private String code;
    private DiscountType discountType;
    private CouponCategory couponCategory;
    private BigDecimal discountValue;
    private BigDecimal maxDiscountAmount;
    private BigDecimal minOrderValue;
    private Integer maxUsage;
    private Integer usedCount;
    private Integer remainingUsage;   // null nếu maxUsage == 0 (không giới hạn)
    private LocalDateTime startAt;
    private LocalDateTime expiredAt;
    private boolean active;           // true nếu đang trong thời hạn và còn lượt dùng
    private LocalDateTime createdAt;
}
