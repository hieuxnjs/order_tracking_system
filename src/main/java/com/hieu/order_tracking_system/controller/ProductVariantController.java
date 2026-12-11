package com.hieu.order_tracking_system.controller;

import com.hieu.order_tracking_system.dto.request.AdjustStockRequest;
import com.hieu.order_tracking_system.dto.request.ProductVariantCreateRequest;
import com.hieu.order_tracking_system.dto.request.ProductVariantUpdateRequest;
import com.hieu.order_tracking_system.dto.response.BaseResponse;
import com.hieu.order_tracking_system.dto.response.ProductVariantResponse;
import com.hieu.order_tracking_system.service.ProductVariantService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
@Tag(name = "Product Variant Management", description = "Quản lý biến thể sản phẩm, tồn kho (Pessimistic Lock) và ảnh biến thể")
public class ProductVariantController {

    private final ProductVariantService productVariantService;

    @GetMapping("/{productId}/variants")
    @Operation(summary = "Lấy danh sách biến thể đang hoạt động của một sản phẩm")
    public ResponseEntity<BaseResponse<List<ProductVariantResponse>>> getVariantsByProductId(
            @PathVariable String productId) {
        return ResponseEntity.ok(BaseResponse.ok(productVariantService.getVariantsByProductId(productId)));
    }

    @GetMapping("/variants/{variantId}")
    @Operation(summary = "Xem chi tiết một biến thể sản phẩm")
    public ResponseEntity<BaseResponse<ProductVariantResponse>> getVariantById(
            @PathVariable String variantId) {
        return ResponseEntity.ok(BaseResponse.ok(productVariantService.getVariantById(variantId)));
    }

    @PostMapping("/{productId}/variants")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "[ADMIN] Thêm biến thể mới cho sản phẩm")
    public ResponseEntity<BaseResponse<ProductVariantResponse>> createVariant(
            @PathVariable String productId,
            @Valid @RequestBody ProductVariantCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(BaseResponse.created(
                        productVariantService.createVariant(productId, request),
                        "Tạo biến thể sản phẩm thành công"
                ));
    }

    @PutMapping("/variants/{variantId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "[ADMIN] Cập nhật thông tin biến thể (tên, SKU, giá, cân nặng)")
    public ResponseEntity<BaseResponse<ProductVariantResponse>> updateVariant(
            @PathVariable String variantId,
            @Valid @RequestBody ProductVariantUpdateRequest request) {
        return ResponseEntity.ok(
                BaseResponse.ok(
                        productVariantService.updateVariant(variantId, request),
                        "Cập nhật biến thể thành công"
                )
        );
    }

    @PatchMapping("/variants/{variantId}/stock")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "[ADMIN] Nhập hoặc điều chỉnh tồn kho biến thể (khóa bằng Pessimistic Lock)")
    public ResponseEntity<BaseResponse<ProductVariantResponse>> adjustStock(
            @PathVariable String variantId,
            @Valid @RequestBody AdjustStockRequest request) {
        return ResponseEntity.ok(
                BaseResponse.ok(
                        productVariantService.adjustStock(variantId, request),
                        "Điều chỉnh tồn kho thành công"
                )
        );
    }

    @PostMapping(value = "/variants/{variantId}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "[ADMIN] Tải lên hoặc thay đổi ảnh riêng cho biến thể qua Cloudinary")
    public ResponseEntity<BaseResponse<ProductVariantResponse>> uploadVariantImage(
            @PathVariable String variantId,
            @RequestPart("file") MultipartFile file) {
        return ResponseEntity.ok(
                BaseResponse.ok(
                        productVariantService.uploadVariantImage(variantId, file),
                        "Cập nhật ảnh biến thể thành công"
                )
        );
    }

    @DeleteMapping("/variants/{variantId}/image")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "[ADMIN] Xóa ảnh riêng của biến thể trên Cloudinary")
    public ResponseEntity<BaseResponse<ProductVariantResponse>> deleteVariantImage(
            @PathVariable String variantId) {
        return ResponseEntity.ok(
                BaseResponse.ok(
                        productVariantService.deleteVariantImage(variantId),
                        "Xóa ảnh biến thể thành công"
                )
        );
    }

    @DeleteMapping("/variants/{variantId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "[ADMIN] Xóa mềm biến thể sản phẩm")
    public ResponseEntity<BaseResponse<Void>> deleteVariant(@PathVariable String variantId) {
        productVariantService.deleteVariant(variantId);
        return ResponseEntity.ok(BaseResponse.ok(null, "Xóa biến thể thành công"));
    }
}