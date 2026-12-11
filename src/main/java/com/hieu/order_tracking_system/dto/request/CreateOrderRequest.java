package com.hieu.order_tracking_system.dto.request;

import com.hieu.order_tracking_system.enums.CarrierCode;
import com.hieu.order_tracking_system.enums.PaymentMethod;
import com.hieu.order_tracking_system.enums.PaymentProvider;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class CreateOrderRequest {

    @NotEmpty(message = "Vui lòng chọn ít nhất một sản phẩm từ giỏ hàng để đặt hàng")
    private List<String> cartItemIds;

    @NotBlank(message = "Vui lòng chọn địa chỉ giao hàng")
    private String addressId;

    // Nếu null, hệ thống tự động gán đơn vị vận chuyển có phí ship rẻ nhất
    private CarrierCode carrierCode;

    @NotNull(message = "Phương thức thanh toán (COD / ONLINE) không được để trống")
    private PaymentMethod paymentMethod;

    // Bắt buộc khi paymentMethod = ONLINE (VNPAY, MOMO, STRIPE)
    private PaymentProvider paymentProvider;

    private String discountCouponCode;

    private String freeshipCouponCode;

    @Size(max = 500, message = "Ghi chú tối đa 500 ký tự")
    private String note;
}
