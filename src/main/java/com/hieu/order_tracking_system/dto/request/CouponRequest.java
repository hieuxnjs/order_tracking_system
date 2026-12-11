package com.hieu.order_tracking_system.dto.request;

import com.hieu.order_tracking_system.enums.CouponCategory;
import com.hieu.order_tracking_system.enums.DiscountType;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class CouponRequest {

    @NotBlank(message = "Mã giảm giá không được để trống")
    @Size(min = 3, max = 50, message = "Mã giảm giá phải từ 3 đến 50 ký tự")
    @Pattern(regexp = "^[A-Za-z0-9_-]+$", message = "Mã giảm giá chỉ được chứa chữ, số, dấu gạch ngang hoặc gạch dưới")
    private String code;

    @NotNull(message = "Loại giảm giá (PERCENT / FIXED) không được để trống")
    private DiscountType discountType;

    @NotNull(message = "Nhóm mã (DISCOUNT / FREESHIP) không được để trống")
    private CouponCategory couponCategory;

    @NotNull(message = "Giá trị giảm không được để trống")
    @DecimalMin(value = "0.01", message = "Giá trị giảm phải lớn hơn 0")
    private BigDecimal discountValue;

    @DecimalMin(value = "0.00", message = "Mức giảm tối đa không được âm")
    private BigDecimal maxDiscountAmount;

    @NotNull(message = "Giá trị đơn hàng tối thiểu không được để trống")
    @DecimalMin(value = "0.00", message = "Giá trị đơn hàng tối thiểu không được âm")
    private BigDecimal minOrderValue;

    @NotNull(message = "Số lượt sử dụng tối đa không được để trống (0 = không giới hạn)")
    @Min(value = 0, message = "Số lượt sử dụng tối đa không được âm")
    private Integer maxUsage;

    private LocalDateTime startAt;

    private LocalDateTime expiredAt;
}