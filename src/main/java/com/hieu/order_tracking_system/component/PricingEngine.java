package com.hieu.order_tracking_system.component;

import com.hieu.order_tracking_system.dto.PricingResult;
import com.hieu.order_tracking_system.entity.CartItem;
import com.hieu.order_tracking_system.entity.Coupon;
import com.hieu.order_tracking_system.enums.CouponCategory;
import com.hieu.order_tracking_system.enums.DiscountType;
import com.hieu.order_tracking_system.exception.AppException;
import com.hieu.order_tracking_system.exception.ErrorCode;
import com.hieu.order_tracking_system.respository.CouponRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class PricingEngine {
    private final CouponRepo couponRepo;

    public PricingResult calculatePricing(List<CartItem> items, String discountCode, String freeshipCode) {
        PricingResult result = new PricingResult();
        int totalWeightGram = 0;

        // tính tiền hàng và khối lượng
        for (CartItem item : items) {
            BigDecimal price = item.getProductVariant().getPrice();
            BigDecimal quantity = new BigDecimal(item.getQuantity());
            result.setSubtotal(result.getSubtotal().add(price.multiply(quantity)));

            int weight = item.getProductVariant().getProduct().getWeightGram();
            totalWeightGram = totalWeightGram + (weight * item.getQuantity());
        }

        // tính phí ship
        result.setShippingFee(new BigDecimal("30000.00"));
        if (totalWeightGram > 1000) {
            int extraWeight = totalWeightGram - 1000;
            int extraBlocks = (int) Math.ceil((double) extraWeight / 500);
            BigDecimal extraFee = new BigDecimal("5000.00").multiply(new BigDecimal(extraBlocks));
            result.setShippingFee(result.getShippingFee().add(extraFee));
        }

        // tính coupon tiền
        if (discountCode != null && !discountCode.isEmpty()) {
            Coupon coupon = validateAndGetCoupon(discountCode, CouponCategory.DISCOUNT, result.getSubtotal());
            result.setUsedDiscountCoupon(coupon);

            if (coupon.getDiscountType() == DiscountType.FIXED) {
                result.setDiscountAmount(coupon.getDiscountValue());
            } else {
                BigDecimal percentage = coupon.getDiscountValue().divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
                result.setDiscountAmount(result.getSubtotal().multiply(percentage));
            }

            if (result.getDiscountAmount().compareTo(result.getSubtotal()) > 0) {
                result.setDiscountAmount(result.getSubtotal());
            }
        }

        // tính coupon ship
        if (freeshipCode != null && !freeshipCode.isEmpty()) {
            Coupon coupon = validateAndGetCoupon(freeshipCode, CouponCategory.FREESHIP, result.getSubtotal());
            result.setUsedFreeshipCoupon(coupon);

            BigDecimal freeshipDiscount = BigDecimal.ZERO;
            if (coupon.getDiscountType() == DiscountType.FIXED) {
                freeshipDiscount = coupon.getDiscountValue();
            } else {
                BigDecimal percentage = coupon.getDiscountValue().divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
                freeshipDiscount = result.getShippingFee().multiply(percentage);
            }

            result.setShippingFee(result.getShippingFee().subtract(freeshipDiscount));
            if (result.getShippingFee().compareTo(BigDecimal.ZERO) < 0) {
                result.setShippingFee(BigDecimal.ZERO);
            }
        }

        //tính tổng
        result.setGrandTotal(result.getSubtotal().subtract(result.getDiscountAmount()).add(result.getShippingFee()));

        return result;
    }

    private Coupon validateAndGetCoupon(String code, CouponCategory expectedCategory, BigDecimal subtotal) {
        Optional<Coupon> couponOpt = couponRepo.findByCodeAndDeletedFalse(code);
        if (couponOpt.isEmpty()) throw new AppException(ErrorCode.COUPON_INVALID);
        Coupon coupon = couponOpt.get();
        if (coupon.getCouponCategory() != expectedCategory) {
            throw new AppException(ErrorCode.COUPON_INVALID);
        }
        if (coupon.getExpiredAt() != null && coupon.getExpiredAt().isBefore(LocalDateTime.now())) throw new AppException(ErrorCode.COUPON_INVALID);
        if (coupon.getMaxUsage() != null && coupon.getUsedCount() >= coupon.getMaxUsage()) throw new AppException(ErrorCode.COUPON_INVALID);
        if (coupon.getMinOrderValue() != null && subtotal.compareTo(coupon.getMinOrderValue()) < 0) throw new AppException(ErrorCode.COUPON_INVALID);
        return coupon;
    }
}
