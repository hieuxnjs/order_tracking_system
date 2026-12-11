package com.hieu.order_tracking_system.service;

import com.hieu.order_tracking_system.dto.request.AdjustStockRequest;
import com.hieu.order_tracking_system.dto.request.ProductVariantCreateRequest;
import com.hieu.order_tracking_system.dto.request.ProductVariantUpdateRequest;
import com.hieu.order_tracking_system.dto.response.ProductVariantResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ProductVariantService {
    List<ProductVariantResponse> getVariantsByProductId(String productId);
    ProductVariantResponse getVariantById(String variantId);
    ProductVariantResponse createVariant(String productId, ProductVariantCreateRequest request);
    ProductVariantResponse updateVariant(String variantId, ProductVariantUpdateRequest request);
    ProductVariantResponse adjustStock(String variantId, AdjustStockRequest request);
    ProductVariantResponse uploadVariantImage(String variantId, MultipartFile file);
    ProductVariantResponse deleteVariantImage(String variantId);
    void deleteVariant(String variantId);
}