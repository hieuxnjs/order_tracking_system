package com.hieu.order_tracking_system.service;

import com.hieu.order_tracking_system.dto.response.CouponRes;

import java.math.BigDecimal;
import java.util.List;

public interface CouponService {

    List<CouponRes> getAvailableCoupons(BigDecimal subtotal);
}
