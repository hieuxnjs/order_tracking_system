package com.hieu.order_tracking_system.dto.request;

import com.hieu.order_tracking_system.enums.CarrierCode;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class CheckoutPreviewRequest {

    @NotEmpty(message = "Vui lòng chọn ít nhất một sản phẩm để thanh toán")
    private List<String> cartItemIds;

    // Tùy chọn: nếu null, hệ thống tự lấy địa chỉ mặc định của người dùng
    private String addressId;

    // Tùy chọn: nếu null, hệ thống tự chọn đơn vị vận chuyển có phí ship rẻ nhất
    private CarrierCode carrierCode;

    // Tùy chọn: mã giảm giá đơn hàng (DISCOUNT)
    private String discountCouponCode;

    // Tùy chọn: mã miễn/giảm phí vận chuyển (FREESHIP)
    private String freeshipCouponCode;
}