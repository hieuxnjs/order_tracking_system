package com.hieu.order_tracking_system.mapper;

import com.hieu.order_tracking_system.dto.request.CouponRequest;
import com.hieu.order_tracking_system.dto.response.CouponResponse;
import com.hieu.order_tracking_system.entity.Coupon;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.time.LocalDateTime;

@Mapper(config = BaseMapperConfig.class)
public interface CouponMapper {

    @Mapping(target = "code", expression = "java(request.getCode().trim().toUpperCase())")
    @Mapping(target = "usedCount", ignore = true)
    @Mapping(target = "version", ignore = true)
    Coupon toEntity(CouponRequest request);

    @Mapping(target = "code", expression = "java(request.getCode().trim().toUpperCase())")
    @Mapping(target = "usedCount", ignore = true)
    @Mapping(target = "version", ignore = true)
    void updateEntity(@MappingTarget Coupon coupon, CouponRequest request);

    @Mapping(target = "remainingUsage", expression = "java(calculateRemaining(coupon))")
    @Mapping(target = "active", expression = "java(isCurrentlyActive(coupon))")
    CouponResponse toResponse(Coupon coupon);

    default Integer calculateRemaining(Coupon coupon) {
        if (coupon.getMaxUsage() == null || coupon.getMaxUsage() == 0) {
            return null;
        }
        return Math.max(0, coupon.getMaxUsage() - coupon.getUsedCount());
    }

    default boolean isCurrentlyActive(Coupon coupon) {
        if (Boolean.TRUE.equals(coupon.getDeleted())) {
            return false;
        }
        LocalDateTime now = LocalDateTime.now();
        boolean started = coupon.getStartAt() == null || !now.isBefore(coupon.getStartAt());
        boolean notExpired = coupon.getExpiredAt() == null || !now.isAfter(coupon.getExpiredAt());
        boolean hasQuota = coupon.getMaxUsage() == 0 || coupon.getUsedCount() < coupon.getMaxUsage();
        return started && notExpired && hasQuota;
    }
}
