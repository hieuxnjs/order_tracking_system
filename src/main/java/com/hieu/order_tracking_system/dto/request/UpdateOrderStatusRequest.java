package com.hieu.order_tracking_system.dto.request;

import com.hieu.order_tracking_system.enums.OrderStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateOrderStatusRequest {

    @NotNull(message = "Trạng thái mới không được để trống")
    private OrderStatus newStatus;

    @Size(max = 255, message = "Vị trí tối đa 255 ký tự")
    private String location;

    @Size(max = 500, message = "Mô tả tối đa 500 ký tự")
    private String description;
}