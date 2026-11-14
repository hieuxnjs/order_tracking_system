package com.hieu.order_tracking_system.service;

import com.hieu.order_tracking_system.dto.response.CategoryStorefrontRes;
import com.hieu.order_tracking_system.dto.response.PageResponse;
import com.hieu.order_tracking_system.dto.response.ProductStorefrontRes;

import java.util.List;

public interface StorefrontService {
    List<CategoryStorefrontRes> getFeaturedCategories();
    PageResponse<ProductStorefrontRes> getFeaturedProducts(int page, int size);
    PageResponse<ProductStorefrontRes> searchProducts(String keyword, int page, int size);
}
