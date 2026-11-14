package com.hieu.order_tracking_system.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CartResponse implements Serializable {
    private String cartId;
    private List<CartItemResponse> items;
    private BigDecimal totalCartValue;   //tong ban dau
}
