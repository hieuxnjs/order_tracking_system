package com.hieu.order_tracking_system.dto.response;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PlaceOrderRes implements Serializable {
    private String orderId;
    private String orderCode;
    private BigDecimal grandTotal;
    private String orderStatus;
}
