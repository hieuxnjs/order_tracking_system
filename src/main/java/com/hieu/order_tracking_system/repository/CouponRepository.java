package com.hieu.order_tracking_system.repository;

import com.hieu.order_tracking_system.entity.Coupon;
import com.hieu.order_tracking_system.enums.CouponCategory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface CouponRepository extends JpaRepository<Coupon, String> {

    Optional<Coupon> findByIdAndDeletedFalse(String id);

    Optional<Coupon> findByCodeIgnoreCaseAndDeletedFalse(String code);

    boolean existsByCodeIgnoreCaseAndDeletedFalse(String code);

    boolean existsByCodeIgnoreCaseAndIdNotAndDeletedFalse(String code, String id);

    Page<Coupon> findAllByDeletedFalse(Pageable pageable);

    Page<Coupon> findAllByCouponCategoryAndDeletedFalse(CouponCategory category, Pageable pageable);

    // Danh sách mã đang có hiệu lực và còn lượt sử dụng cho người mua
    @Query("""
            SELECT c FROM Coupon c
            WHERE c.deleted = false
              AND (c.startAt IS NULL OR c.startAt <= :now)
              AND (c.expiredAt IS NULL OR c.expiredAt >= :now)
              AND (c.maxUsage = 0 OR c.usedCount < c.maxUsage)
              AND (:category IS NULL OR c.couponCategory = :category)
            ORDER BY c.expiredAt ASC
            """)
    List<Coupon> findAvailableCoupons(@Param("now") LocalDateTime now,
                                      @Param("category") CouponCategory category);
}
