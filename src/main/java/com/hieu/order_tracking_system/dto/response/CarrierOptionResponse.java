package com.hieu.order_tracking_system.dto.response;

import com.hieu.order_tracking_system.enums.CarrierCode;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Builder
public class CarrierOptionResponse {
    private CarrierCode carrierCode;
    private String displayName;
    private BigDecimal shippingFee;
    private LocalDate estimatedDeliveryDate;
    private boolean selected;
}
