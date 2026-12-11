package com.hieu.order_tracking_system.service.impl;

import com.hieu.order_tracking_system.dto.request.CouponRequest;
import com.hieu.order_tracking_system.dto.response.CouponCheckResponse;
import com.hieu.order_tracking_system.dto.response.CouponResponse;
import com.hieu.order_tracking_system.dto.response.PageResponse;
import com.hieu.order_tracking_system.entity.Coupon;
import com.hieu.order_tracking_system.enums.CouponCategory;
import com.hieu.order_tracking_system.enums.DiscountType;
import com.hieu.order_tracking_system.exception.ApplicationException;
import com.hieu.order_tracking_system.exception.ErrorCode;
import com.hieu.order_tracking_system.mapper.CouponMapper;
import com.hieu.order_tracking_system.repository.CouponRepository;
import com.hieu.order_tracking_system.service.CouponService;
import jakarta.persistence.OptimisticLockException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CouponServiceImpl implements CouponService {

    private static final BigDecimal ONE_HUNDRED = BigDecimal.valueOf(100);

    private final CouponRepository couponRepository;
    private final CouponMapper couponMapper;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<CouponResponse> getAllCoupons(CouponCategory category, Pageable pageable) {
        Page<Coupon> page = (category != null)
                ? couponRepository.findAllByCouponCategoryAndDeletedFalse(category, pageable)
                : couponRepository.findAllByDeletedFalse(pageable);
        return PageResponse.from(page.map(couponMapper::toResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CouponResponse> getAvailableCoupons(CouponCategory category) {
        return couponRepository.findAvailableCoupons(LocalDateTime.now(), category).stream()
                .map(couponMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CouponResponse getCouponById(String id) {
        Coupon coupon = couponRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ApplicationException(ErrorCode.COUPON_NOT_FOUND));
        return couponMapper.toResponse(coupon);
    }

    @Override
    @Transactional(readOnly = true)
    public CouponCheckResponse checkCoupon(String code, BigDecimal orderSubtotal, BigDecimal shippingFee) {
        Coupon coupon = couponRepository.findByCodeIgnoreCaseAndDeletedFalse(code.trim())
                .orElseThrow(() -> new ApplicationException(ErrorCode.COUPON_NOT_FOUND));

        try {
            validateCouponRules(coupon, orderSubtotal);
            BigDecimal baseAmount = (coupon.getCouponCategory() == CouponCategory.FREESHIP)
                    ? (shippingFee != null ? shippingFee : BigDecimal.ZERO)
                    : orderSubtotal;
            BigDecimal discount = calculateDiscountAmount(coupon, baseAmount);

            return CouponCheckResponse.builder()
                    .couponId(coupon.getId())
                    .code(coupon.getCode())
                    .couponCategory(coupon.getCouponCategory())
                    .discountType(coupon.getDiscountType())
                    .estimatedDiscountAmount(discount)
                    .eligible(true)
                    .message("Mã giảm giá hợp lệ và có thể áp dụng")
                    .build();
        } catch (ApplicationException ex) {
            return CouponCheckResponse.builder()
                    .couponId(coupon.getId())
                    .code(coupon.getCode())
                    .couponCategory(coupon.getCouponCategory())
                    .discountType(coupon.getDiscountType())
                    .estimatedDiscountAmount(BigDecimal.ZERO)
                    .eligible(false)
                    .message(ex.getMessage())
                    .build();
        }
    }

    @Override
    @Transactional
    public CouponResponse createCoupon(CouponRequest request) {
        validateRequestBusinessRules(request);
        String normalizedCode = request.getCode().trim().toUpperCase();

        if (couponRepository.existsByCodeIgnoreCaseAndDeletedFalse(normalizedCode)) {
            throw new ApplicationException(
                    ErrorCode.DATA_INTEGRITY_VIOLATION,
                    "Mã giảm giá '" + normalizedCode + "' đã tồn tại"
            );
        }

        Coupon coupon = couponMapper.toEntity(request);
        coupon.setUsedCount(0);
        return couponMapper.toResponse(couponRepository.save(coupon));
    }

    @Override
    @Transactional
    public CouponResponse updateCoupon(String id, CouponRequest request) {
        validateRequestBusinessRules(request);

        Coupon coupon = couponRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ApplicationException(ErrorCode.COUPON_NOT_FOUND));

        String normalizedCode = request.getCode().trim().toUpperCase();
        if (couponRepository.existsByCodeIgnoreCaseAndIdNotAndDeletedFalse(normalizedCode, id)) {
            throw new ApplicationException(
                    ErrorCode.DATA_INTEGRITY_VIOLATION,
                    "Mã giảm giá '" + normalizedCode + "' đã tồn tại"
            );
        }

        if (request.getMaxUsage() > 0 && request.getMaxUsage() < coupon.getUsedCount()) {
            throw new ApplicationException(
                    ErrorCode.VALIDATION_FAILED,
                    "Số lượt tối đa (" + request.getMaxUsage() + ") không được nhỏ hơn số lượt đã sử dụng (" + coupon.getUsedCount() + ")"
            );
        }

        couponMapper.updateEntity(coupon, request);
        return couponMapper.toResponse(couponRepository.save(coupon));
    }

    @Override
    @Transactional
    public void deleteCoupon(String id) {
        Coupon coupon = couponRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ApplicationException(ErrorCode.COUPON_NOT_FOUND));
        coupon.setDeleted(true);
        couponRepository.save(coupon);
    }

    @Override
    @Transactional(readOnly = true)
    public Coupon validateCouponEligibility(String rawCode, CouponCategory expectedCategory, BigDecimal orderSubtotal) {
        Coupon coupon = couponRepository.findByCodeIgnoreCaseAndDeletedFalse(rawCode.trim())
                .orElseThrow(() -> new ApplicationException(
                        ErrorCode.COUPON_NOT_FOUND,
                        "Mã giảm giá '" + rawCode + "' không tồn tại"
                ));

        if (expectedCategory != null && coupon.getCouponCategory() != expectedCategory) {
            throw new ApplicationException(
                    ErrorCode.VALIDATION_FAILED,
                    "Mã '" + coupon.getCode() + "' không thuộc loại " + expectedCategory.name()
            );
        }

        validateCouponRules(coupon, orderSubtotal);
        return coupon;
    }

    @Override
    public BigDecimal calculateDiscountAmount(Coupon coupon, BigDecimal baseAmount) {
        if (coupon == null || baseAmount == null || baseAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal rawDiscount;
        if (coupon.getDiscountType() == DiscountType.PERCENT) {
            rawDiscount = baseAmount
                    .multiply(coupon.getDiscountValue())
                    .divide(ONE_HUNDRED, 2, RoundingMode.HALF_UP);
            if (coupon.getMaxDiscountAmount() != null
                    && rawDiscount.compareTo(coupon.getMaxDiscountAmount()) > 0) {
                rawDiscount = coupon.getMaxDiscountAmount();
            }
        } else {
            rawDiscount = coupon.getDiscountValue();
        }
        return rawDiscount.min(baseAmount).max(BigDecimal.ZERO);
    }

    /**
     * Tăng lượt sử dụng coupon an toàn dưới truy cập đồng thời bằng Optimistic Lock (@Version) + Spring Retry.
     * Lưu ý: dùng saveAndFlush() để ép Hibernate kiểm tra version ngay trong block retry.
     */
    @Override
    @Retryable(
            retryFor = {ObjectOptimisticLockingFailureException.class, OptimisticLockException.class},
            maxAttempts = 3,
            backoff = @Backoff(delay = 100, multiplier = 2)
    )
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public Coupon consumeCouponWithRetry(String couponCode, CouponCategory expectedCategory, BigDecimal orderSubtotal) {
        log.debug("Attempting to consume coupon '{}' with optimistic locking", couponCode);
        Coupon coupon = validateCouponEligibility(couponCode, expectedCategory, orderSubtotal);
        coupon.setUsedCount(coupon.getUsedCount() + 1);
        return couponRepository.saveAndFlush(coupon);
    }

    @Recover
    public Coupon recoverConsumeCoupon(RuntimeException ex,
                                       String couponCode,
                                       CouponCategory expectedCategory,
                                       BigDecimal orderSubtotal) {
        log.warn("Exhausted retries for coupon '{}' due to concurrent updates", couponCode, ex);
        throw new ApplicationException(
                ErrorCode.CONCURRENT_CONFLICT,
                "Mã giảm giá '" + couponCode + "' đang có quá nhiều người sử dụng cùng lúc, vui lòng thử lại"
        );
    }

    /**
     * Hoàn lại lượt sử dụng coupon khi hủy đơn hoặc đơn online hết hạn thanh toán
     */
    @Override
    @Retryable(
            retryFor = {ObjectOptimisticLockingFailureException.class, OptimisticLockException.class},
            maxAttempts = 3,
            backoff = @Backoff(delay = 100, multiplier = 2)
    )
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void releaseCouponUsageWithRetry(String couponId) {
        couponRepository.findById(couponId).ifPresent(coupon -> {
            if (coupon.getUsedCount() > 0) {
                coupon.setUsedCount(coupon.getUsedCount() - 1);
                couponRepository.saveAndFlush(coupon);
            }
        });
    }

    private void validateRequestBusinessRules(CouponRequest request) {
        if (request.getDiscountType() == DiscountType.PERCENT
                && request.getDiscountValue().compareTo(ONE_HUNDRED) > 0) {
            throw new ApplicationException(
                    ErrorCode.VALIDATION_FAILED,
                    "Giá trị giảm theo phần trăm không được vượt quá 100%"
            );
        }
        if (request.getStartAt() != null
                && request.getExpiredAt() != null
                && !request.getExpiredAt().isAfter(request.getStartAt())) {
            throw new ApplicationException(
                    ErrorCode.VALIDATION_FAILED,
                    "Thời gian hết hạn (expiredAt) phải sau thời gian bắt đầu (startAt)"
            );
        }
    }

    private void validateCouponRules(Coupon coupon, BigDecimal orderSubtotal) {
        LocalDateTime now = LocalDateTime.now();
        if ((coupon.getStartAt() != null && now.isBefore(coupon.getStartAt()))
                || (coupon.getExpiredAt() != null && now.isAfter(coupon.getExpiredAt()))) {
            throw new ApplicationException(ErrorCode.COUPON_EXPIRED);
        }
        if (coupon.getMaxUsage() > 0 && coupon.getUsedCount() >= coupon.getMaxUsage()) {
            throw new ApplicationException(ErrorCode.COUPON_USAGE_EXCEEDED);
        }
        if (orderSubtotal != null && orderSubtotal.compareTo(coupon.getMinOrderValue()) < 0) {
            throw new ApplicationException(
                    ErrorCode.COUPON_MIN_ORDER_NOT_MET,
                    "Đơn hàng cần tối thiểu " + coupon.getMinOrderValue() + " để áp dụng mã " + coupon.getCode()
            );
        }
    }
}