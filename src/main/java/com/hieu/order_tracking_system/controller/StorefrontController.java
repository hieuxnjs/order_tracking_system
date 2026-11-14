package com.hieu.order_tracking_system.controller;

import com.hieu.order_tracking_system.dto.response.BaseResponse;
import com.hieu.order_tracking_system.dto.response.CategoryStorefrontRes;
import com.hieu.order_tracking_system.dto.response.PageResponse;
import com.hieu.order_tracking_system.dto.response.ProductStorefrontRes;
import com.hieu.order_tracking_system.service.StorefrontService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/storefront")
@RequiredArgsConstructor
public class StorefrontController {
    private final StorefrontService storefrontService;

    // api lấy danh mục nổi bật
    @GetMapping("/categories")
    public ResponseEntity<BaseResponse<List<CategoryStorefrontRes>>> getCategories() {
        return ResponseEntity.ok(BaseResponse.success(
                storefrontService.getFeaturedCategories(),
                "Lấy danh sách danh mục thành công"
        ));
    }

    //api lấy danh sách sản phẩm nổi bật
    @GetMapping("/products/featured")
    public ResponseEntity<BaseResponse<PageResponse<ProductStorefrontRes>>> getFeaturedProducts(@RequestParam(value = "page", defaultValue = "0") int page, @RequestParam(value = "size", defaultValue = "8") int size) {
        return ResponseEntity.ok(BaseResponse.success(
                storefrontService.getFeaturedProducts(page, size),
                "Lấy danh sách sản phẩm nổi bật thành công"
        ));
    }

    // api tìm kiếm
    @GetMapping("/products/search")
    public ResponseEntity<BaseResponse<PageResponse<ProductStorefrontRes>>> searchProducts(@RequestParam("keyword") String keyword, @RequestParam(value = "page", defaultValue = "0") int page, @RequestParam(value = "size", defaultValue = "10") int size) {
        return ResponseEntity.ok(BaseResponse.success(
                storefrontService.searchProducts(keyword, page, size),
                "Tìm kiếm thành công"
        ));
    }
}
