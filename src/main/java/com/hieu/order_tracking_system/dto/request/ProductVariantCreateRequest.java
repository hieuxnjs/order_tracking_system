package com.hieu.order_tracking_system.dto.request;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class ProductVariantCreateRequest {

    @NotBlank(message = "Tên biến thể không được để trống")
    @Size(max = 255, message = "Tên biến thể tối đa 255 ký tự")
    private String variantName;

    @NotBlank(message = "Mã SKU không được để trống")
    @Size(max = 100, message = "Mã SKU tối đa 100 ký tự")
    @Pattern(regexp = "^[A-Za-z0-9_-]+$", message = "SKU chỉ được chứa chữ, số, dấu gạch ngang hoặc gạch dưới")
    private String sku;

    @NotNull(message = "Giá bán không được để trống")
    @DecimalMin(value = "0.00", message = "Giá bán không được âm")
    private BigDecimal price;

    @NotNull(message = "Trọng lượng (gram) không được để trống")
    @Min(value = 0, message = "Trọng lượng không được âm")
    private Integer weightGram;

    @NotNull(message = "Số lượng tồn kho không được để trống")
    @Min(value = 0, message = "Số lượng tồn kho không được âm")
    private Integer quantityInStock;
}