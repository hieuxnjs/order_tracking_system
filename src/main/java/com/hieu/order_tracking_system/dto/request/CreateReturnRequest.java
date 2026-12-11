package com.hieu.order_tracking_system.dto.request;

import com.hieu.order_tracking_system.enums.ReturnOriginType;
import com.hieu.order_tracking_system.enums.ReturnReason;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class CreateReturnRequest {

    @NotBlank(message = "orderId không được để trống")
    private String orderId;

    @NotNull(message = "Lý do hoàn trả không được để trống")
    private ReturnReason reason;

    // Tùy chọn: USER tự gán CUSTOMER, SHIPPER tự gán CARRIER, ADMIN có thể chọn rõ
    private ReturnOriginType originType;

    // Tùy chọn: nếu null hệ thống tự tính số tiền hàng (subtotal - discountAmount)
    @DecimalMin(value = "0.00", message = "Số tiền hoàn không được âm")
    private BigDecimal refundAmount;

    @Size(max = 1000, message = "Ghi chú tối đa 1000 ký tự")
    private String notes;
}
