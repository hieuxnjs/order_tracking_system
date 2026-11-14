package com.hieu.order_tracking_system.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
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
public class PlaceOrderReq implements Serializable {

    @NotEmpty
    private List<String> cartItemIds;

    @NotBlank
    private String addressId;

    private String discountCode;
    private String freeshipCode;

    private String note;

    @NotBlank
    private String paymentMethod;
}
