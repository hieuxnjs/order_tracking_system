package com.hieu.order_tracking_system.dto.response;

import com.hieu.order_tracking_system.enums.CarrierCode;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Getter
@Builder
public class CheckoutPreviewResponse {
    private List<CartItemResponse> selectedItems;
    private AddressResponse shippingAddress;           // null nếu user chưa tạo địa chỉ nào
    private CarrierCode selectedCarrier;
    private LocalDate estimatedDeliveryDate;
    private List<CarrierOptionResponse> carrierOptions; // Danh sách hãng ship để khách đổi trên màn thanh toán

    private int totalQuantity;
    private int totalWeightGram;

    private String appliedDiscountCouponCode;
    private String appliedFreeshipCouponCode;

    private BigDecimal subtotal;
    private BigDecimal discountAmount;
    private BigDecimal shippingFee;
    private BigDecimal shippingDiscountAmount;
    private BigDecimal grandTotal;
}
