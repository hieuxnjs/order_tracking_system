package com.hieu.order_tracking_system.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class OrderSummaryReq implements Serializable {

    @NotEmpty(message = "Hãy chọn sản phẩm")
    private List<String> cartItemIds;

    @NotNull(message = "Hãy chọn địa chỉ giao hàng")
    private String addressId;

    private String discountCode;

    private String freeshipCode;
}
