package com.hieu.order_tracking_system.service.impl;

import com.hieu.order_tracking_system.dto.response.CouponRes;
import com.hieu.order_tracking_system.entity.Coupon;
import com.hieu.order_tracking_system.respository.CouponRepo;
import com.hieu.order_tracking_system.service.CouponService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CouponServiceImpl implements CouponService {

    private final CouponRepo couponRepo;

    @Override
    public List<CouponRes> getAvailableCoupons(BigDecimal subtotal) {

        LocalDateTime now = LocalDateTime.now();
        List<Coupon> activeCoupons = couponRepo.findAvailableCoupons(now);

        List<CouponRes> responseList = new ArrayList<>();

        for (Coupon coupon : activeCoupons) {
            CouponRes couponRes = new CouponRes();
            couponRes.setId(coupon.getId());
            couponRes.setCode(coupon.getCode());
            couponRes.setDiscountType(coupon.getDiscountType());
            couponRes.setCouponCategory(coupon.getCouponCategory());
            couponRes.setDiscountValue(coupon.getDiscountValue());
            couponRes.setMinOrderValue(coupon.getMinOrderValue());

            if (subtotal == null) {

                couponRes.setIsEligible(true);
                couponRes.setIneligibilityReason(null);
            } else {

                BigDecimal minOrder = coupon.getMinOrderValue();

                if (minOrder != null && subtotal.compareTo(minOrder) < 0) {
                    couponRes.setIsEligible(false);
                    couponRes.setIneligibilityReason("Đơn hàng tối thiểu " + minOrder + "đ");
                } else {

                    couponRes.setIsEligible(true);
                    couponRes.setIneligibilityReason(null);
                }
            }

            responseList.add(couponRes);
        }

        return responseList;
    }
}
