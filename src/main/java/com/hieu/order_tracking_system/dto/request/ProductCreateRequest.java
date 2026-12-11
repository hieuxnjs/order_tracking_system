package com.hieu.order_tracking_system.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ProductCreateRequest {

    private String categoryId;

    @NotBlank(message = "Tên sản phẩm không được để trống")
    @Size(max = 255, message = "Tên sản phẩm tối đa 255 ký tự")
    private String name;

    private String description;

    private String galleryUrls;

    // Tùy chọn: cho phép tạo kèm danh sách biến thể ban đầu ngay trong 1 lần gọi
    @Valid
    private List<ProductVariantCreateRequest> variants;
}
