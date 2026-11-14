package com.hieu.order_tracking_system.controller;

import com.hieu.order_tracking_system.dto.request.ProductSaveReq;
import com.hieu.order_tracking_system.dto.response.BaseResponse;
import com.hieu.order_tracking_system.dto.response.PageResponse;
import com.hieu.order_tracking_system.dto.response.ProductListRes;
import com.hieu.order_tracking_system.dto.response.ProductStatsRes;
import com.hieu.order_tracking_system.service.ProductService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    // api:thống kê kho hàng và sản phẩm
    @PreAuthorize("hasAnyRole('ADMIN', 'SELLER')")
    @GetMapping("/admin/stats")
    public ResponseEntity<BaseResponse<ProductStatsRes>> getStats() {
        return ResponseEntity.ok(BaseResponse.success(productService.getInventoryStats(), "Lấy thống kê thành công"));
    }

    // api: lấy danh sách  sản phẩmphân trang
    @PreAuthorize("hasAnyRole('ADMIN', 'SELLER')")
    @GetMapping("/admin")
    public ResponseEntity<BaseResponse<PageResponse<ProductListRes>>> getProducts(
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(BaseResponse.success(productService.getAdminProducts(page, size), "Lấy danh sách thành công"));
    }

    // api:xem chi tiết sản phẩm
    @PreAuthorize("hasAnyRole('ADMIN', 'SELLER')")
    @GetMapping("/admin/{variantId}")
    public ResponseEntity<BaseResponse<ProductListRes>> getProductDetail(@PathVariable String variantId) {
        return ResponseEntity.ok(BaseResponse.success(productService.getProductDetail(variantId), "Lấy chi tiết thành công"));
    }

    // api: cập nhật sản phẩm
    @PreAuthorize("hasAnyRole('ADMIN', 'SELLER')")
    @PutMapping("/admin/{variantId}")
    public ResponseEntity<BaseResponse<ProductListRes>> updateProduct(@PathVariable String variantId, @RequestBody ProductSaveReq req) {
        return ResponseEntity.ok(BaseResponse.success(productService.saveProduct(variantId, req), "Cập nhật thành công"));
    }

    // api:thêm sản phẩm
    @PreAuthorize("hasAnyRole('ADMIN', 'SELLER')")
    @PostMapping("/admin")
    public ResponseEntity<BaseResponse<ProductListRes>> createProduct(@RequestBody ProductSaveReq req) {
        return ResponseEntity.ok(BaseResponse.success(productService.saveProduct(null, req), "Thêm thành công"));
    }

    // api:xuất execl
    @PreAuthorize("hasAnyRole('ADMIN', 'SELLER')")
    @GetMapping("/admin/export")
    public void exportProducts(HttpServletResponse response) {
        try {
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String fileName = URLEncoder.encode("Ton_Kho_" + timestamp, StandardCharsets.UTF_8).replaceAll("\\+", "%20");
            response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");

            productService.exportProductsToExcel(response);

        } catch (Exception e) {
            response.reset();
            response.setContentType("application/json");
            response.setCharacterEncoding("utf-8");
            try {
                response.getWriter().println("{ \"code\": 500, \"message\": \"Lỗi xuất Excel\" }");
            } catch (Exception ignored) {}
        }
    }
}
