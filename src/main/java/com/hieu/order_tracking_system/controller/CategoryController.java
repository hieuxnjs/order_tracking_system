package com.hieu.order_tracking_system.controller;

import com.hieu.order_tracking_system.dto.request.CategoryRequest;
import com.hieu.order_tracking_system.dto.response.BaseResponse;
import com.hieu.order_tracking_system.dto.response.CategoryResponse;
import com.hieu.order_tracking_system.dto.response.CategoryTreeResponse;
import com.hieu.order_tracking_system.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/v1/categories")
@RequiredArgsConstructor
@Tag(name = "Category Management", description = "Quản lý danh mục sản phẩm đa cấp và hình ảnh Cloudinary")
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping
    @Operation(summary = "Lấy danh sách toàn bộ danh mục (dạng phẳng)")
    public ResponseEntity<BaseResponse<List<CategoryResponse>>> getAllCategories() {
        return ResponseEntity.ok(BaseResponse.ok(categoryService.getAllCategories()));
    }

    @GetMapping("/tree")
    @Operation(summary = "Lấy cây danh mục cha - con cho Storefront")
    public ResponseEntity<BaseResponse<List<CategoryTreeResponse>>> getCategoryTree() {
        return ResponseEntity.ok(BaseResponse.ok(categoryService.getCategoryTree()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Xem chi tiết một danh mục")
    public ResponseEntity<BaseResponse<CategoryResponse>> getCategoryById(@PathVariable String id) {
        return ResponseEntity.ok(BaseResponse.ok(categoryService.getCategoryById(id)));
    }

    @PostMapping
    @Operation(summary = "[ADMIN] Tạo mới danh mục")
    public ResponseEntity<BaseResponse<CategoryResponse>> createCategory(
            @Valid @RequestBody CategoryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(BaseResponse.created(categoryService.createCategory(request), "Tạo danh mục thành công"));
    }

    @PutMapping("/{id}")
    @Operation(summary = "[ADMIN] Cập nhật thông tin danh mục")
    public ResponseEntity<BaseResponse<CategoryResponse>> updateCategory(
            @PathVariable String id,
            @Valid @RequestBody CategoryRequest request) {
        return ResponseEntity.ok(
                BaseResponse.ok(categoryService.updateCategory(id, request), "Cập nhật danh mục thành công")
        );
    }

    @PostMapping(value = "/{id}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "[ADMIN] Tải lên hoặc thay thế ảnh danh mục qua Cloudinary")
    public ResponseEntity<BaseResponse<CategoryResponse>> uploadCategoryImage(
            @PathVariable String id,
            @RequestPart("file") MultipartFile file) {
        return ResponseEntity.ok(
                BaseResponse.ok(categoryService.uploadCategoryImage(id, file), "Cập nhật ảnh danh mục thành công")
        );
    }

    @DeleteMapping("/{id}/image")
    @Operation(summary = "[ADMIN] Xóa ảnh danh mục trên Cloudinary")
    public ResponseEntity<BaseResponse<CategoryResponse>> deleteCategoryImage(@PathVariable String id) {
        return ResponseEntity.ok(
                BaseResponse.ok(categoryService.deleteCategoryImage(id), "Xóa ảnh danh mục thành công")
        );
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "[ADMIN] Xóa mềm danh mục")
    public ResponseEntity<BaseResponse<Void>> deleteCategory(@PathVariable String id) {
        categoryService.deleteCategory(id);
        return ResponseEntity.ok(BaseResponse.ok(null, "Xóa danh mục thành công"));
    }
}
