package com.hieu.order_tracking_system.service;

import com.hieu.order_tracking_system.dto.request.ProductSaveReq;
import com.hieu.order_tracking_system.dto.response.PageResponse;
import com.hieu.order_tracking_system.dto.response.ProductListRes;
import com.hieu.order_tracking_system.dto.response.ProductStatsRes;
import jakarta.servlet.http.HttpServletResponse;

public interface ProductService {

    ProductStatsRes getInventoryStats();

    PageResponse<ProductListRes> getAdminProducts(int page, int size);

    ProductListRes getProductDetail(String variantId);

    ProductListRes saveProduct(String variantId, ProductSaveReq req);

    void exportProductsToExcel(HttpServletResponse response);
}
