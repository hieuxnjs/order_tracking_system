// dto/request/UpdateReturnStatusRequest.java
package com.hieu.order_tracking_system.dto.request;

import com.hieu.order_tracking_system.enums.ReturnStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class UpdateReturnStatusRequest {

    @NotNull(message = "Trạng thái hoàn trả mới không được để trống")
    private ReturnStatus newStatus;

    // ADMIN có thể chốt lại số tiền hoàn thực tế trước khi chuyển sang REFUNDED
    @DecimalMin(value = "0.00", message = "Số tiền hoàn không được âm")
    private BigDecimal refundAmount;

    @Size(max = 1000, message = "Ghi chú tối đa 1000 ký tự")
    private String notes;
}