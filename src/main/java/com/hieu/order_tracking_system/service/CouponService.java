package com.hieu.order_tracking_system.service;

import com.hieu.order_tracking_system.dto.request.CouponRequest;
import com.hieu.order_tracking_system.dto.response.CouponCheckResponse;
import com.hieu.order_tracking_system.dto.response.CouponResponse;
import com.hieu.order_tracking_system.dto.response.PageResponse;
import com.hieu.order_tracking_system.entity.Coupon;
import com.hieu.order_tracking_system.enums.CouponCategory;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;

public interface CouponService {
    PageResponse<CouponResponse> getAllCoupons(CouponCategory category, Pageable pageable);
    List<CouponResponse> getAvailableCoupons(CouponCategory category);
    CouponResponse getCouponById(String id);
    CouponCheckResponse checkCoupon(String code, BigDecimal orderSubtotal, BigDecimal shippingFee);
    CouponResponse createCoupon(CouponRequest request);
    CouponResponse updateCoupon(String id, CouponRequest request);
    void deleteCoupon(String id);

    // Dùng nội bộ cho CartService (preview) & OrderService (checkout)
    Coupon validateCouponEligibility(String rawCode, CouponCategory expectedCategory, BigDecimal orderSubtotal);
    BigDecimal calculateDiscountAmount(Coupon coupon, BigDecimal baseAmount);
    Coupon consumeCouponWithRetry(String couponCode, CouponCategory expectedCategory, BigDecimal orderSubtotal);
    void releaseCouponUsageWithRetry(String couponId);
}