package com.hieu.order_tracking_system.service;

import com.hieu.order_tracking_system.dto.request.ProductCreateRequest;
import com.hieu.order_tracking_system.dto.request.ProductUpdateRequest;
import com.hieu.order_tracking_system.dto.response.PageResponse;
import com.hieu.order_tracking_system.dto.response.ProductDetailResponse;
import com.hieu.order_tracking_system.dto.response.ProductSummaryResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;

public interface ProductService {
    PageResponse<ProductSummaryResponse> searchProducts(
            String keyword,
            String categoryId,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Boolean inStockOnly,
            Pageable pageable
    );
    ProductDetailResponse getProductDetail(String id);
    ProductDetailResponse createProduct(ProductCreateRequest request);
    ProductDetailResponse updateProduct(String id, ProductUpdateRequest request);
    ProductDetailResponse uploadProductImage(String id, MultipartFile file);
    ProductDetailResponse deleteProductImage(String id);
    void deleteProduct(String id);
}
