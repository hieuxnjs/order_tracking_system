package com.hieu.order_tracking_system.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AdjustStockRequest {

    /**
     * Giá trị điều chỉnh tương đối: dương (+) là nhập thêm kho, âm (-) là trừ kho/xuất hủy.
     * Dùng delta thay vì ghi đè tuyệt đối giúp an toàn tuyệt đối khi có đơn hàng đặt song song.
     */
    @NotNull(message = "Số lượng điều chỉnh (delta) không được để trống")
    private Integer delta;
}