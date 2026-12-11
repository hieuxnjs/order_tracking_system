package com.hieu.order_tracking_system.controller;

import com.hieu.order_tracking_system.dto.request.ProductCreateRequest;
import com.hieu.order_tracking_system.dto.request.ProductUpdateRequest;
import com.hieu.order_tracking_system.dto.response.BaseResponse;
import com.hieu.order_tracking_system.dto.response.PageResponse;
import com.hieu.order_tracking_system.dto.response.ProductDetailResponse;
import com.hieu.order_tracking_system.dto.response.ProductSummaryResponse;
import com.hieu.order_tracking_system.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.Set;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
@Tag(name = "Product Management", description = "Tìm kiếm, lọc sản phẩm Storefront và quản trị sản phẩm (Cloudinary)")
public class ProductController {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("createdAt", "updatedAt", "name");

    private final ProductService productService;

    @GetMapping
    @Operation(summary = "Tìm kiếm & lọc động sản phẩm (keyword, category, khoảng giá, còn hàng)")
    public ResponseEntity<BaseResponse<PageResponse<ProductSummaryResponse>>> searchProducts(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String categoryId,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Boolean inStockOnly,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir
    ) {
        String safeSortField = ALLOWED_SORT_FIELDS.contains(sortBy) ? sortBy : "createdAt";
        Sort.Direction direction = "asc".equalsIgnoreCase(sortDir) ? Sort.Direction.ASC : Sort.Direction.DESC;
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100), Sort.by(direction, safeSortField));

        return ResponseEntity.ok(
                BaseResponse.ok(productService.searchProducts(keyword, categoryId, minPrice, maxPrice, inStockOnly, pageable))
        );
    }

    @GetMapping("/{id}")
    @Operation(summary = "Xem chi tiết sản phẩm kèm toàn bộ biến thể")
    public ResponseEntity<BaseResponse<ProductDetailResponse>> getProductDetail(@PathVariable String id) {
        return ResponseEntity.ok(BaseResponse.ok(productService.getProductDetail(id)));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "[ADMIN] Tạo sản phẩm mới (có thể kèm danh sách biến thể ban đầu)")
    public ResponseEntity<BaseResponse<ProductDetailResponse>> createProduct(
            @Valid @RequestBody ProductCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(BaseResponse.created(productService.createProduct(request), "Tạo sản phẩm thành công"));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "[ADMIN] Cập nhật thông tin sản phẩm")
    public ResponseEntity<BaseResponse<ProductDetailResponse>> updateProduct(
            @PathVariable String id,
            @Valid @RequestBody ProductUpdateRequest request) {
        return ResponseEntity.ok(
                BaseResponse.ok(productService.updateProduct(id, request), "Cập nhật sản phẩm thành công")
        );
    }

    @PostMapping(value = "/{id}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "[ADMIN] Tải lên hoặc thay đổi ảnh đại diện sản phẩm qua Cloudinary")
    public ResponseEntity<BaseResponse<ProductDetailResponse>> uploadProductImage(
            @PathVariable String id,
            @RequestPart("file") MultipartFile file) {
        return ResponseEntity.ok(
                BaseResponse.ok(productService.uploadProductImage(id, file), "Cập nhật ảnh sản phẩm thành công")
        );
    }

    @DeleteMapping("/{id}/image")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "[ADMIN] Xóa ảnh đại diện sản phẩm trên Cloudinary")
    public ResponseEntity<BaseResponse<ProductDetailResponse>> deleteProductImage(@PathVariable String id) {
        return ResponseEntity.ok(
                BaseResponse.ok(productService.deleteProductImage(id), "Xóa ảnh sản phẩm thành công")
        );
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "[ADMIN] Xóa mềm sản phẩm và toàn bộ biến thể liên quan")
    public ResponseEntity<BaseResponse<Void>> deleteProduct(@PathVariable String id) {
        productService.deleteProduct(id);
        return ResponseEntity.ok(BaseResponse.ok(null, "Xóa sản phẩm thành công"));
    }
}