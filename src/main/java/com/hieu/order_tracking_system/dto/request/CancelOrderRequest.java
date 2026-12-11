package com.hieu.order_tracking_system.dto.request;

import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CancelOrderRequest {

    @Size(max = 500, message = "Lý do hủy đơn tối đa 500 ký tự")
    private String reason;
}