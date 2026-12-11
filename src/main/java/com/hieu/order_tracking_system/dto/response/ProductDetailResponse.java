package com.hieu.order_tracking_system.dto.response;

import com.hieu.order_tracking_system.enums.StockStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductDetailResponse {
    private String id;
    private String categoryId;
    private String categoryName;
    private String name;
    private String description;
    private String imageUrl;
    private String galleryUrls;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    private int totalStock;
    private StockStatus stockStatus;
    private String stockStatusLabel;
    private List<ProductVariantResponse> variants;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}