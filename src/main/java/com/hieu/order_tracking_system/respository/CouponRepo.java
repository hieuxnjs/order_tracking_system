package com.hieu.order_tracking_system.respository;


import com.hieu.order_tracking_system.entity.Coupon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface CouponRepo extends JpaRepository<Coupon,String> {
    Optional<Coupon> findByCodeAndDeletedFalse(String code);

    @Query("SELECT c FROM Coupon c WHERE c.deleted = false " +
            "AND (c.expiredAt IS NULL OR c.expiredAt > :now) " +
            "AND (c.maxUsage IS NULL OR c.usedCount < c.maxUsage) " +
            "ORDER BY c.discountValue DESC")
    List<Coupon> findAvailableCoupons(@Param("now") LocalDateTime now);
}
