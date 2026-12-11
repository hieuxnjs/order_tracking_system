package com.hieu.order_tracking_system.dto.response;

import com.hieu.order_tracking_system.enums.StockStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductSummaryResponse {
    private String id;
    private String categoryId;
    private String categoryName;
    private String name;
    private String imageUrl;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    private int totalStock;
    private int variantCount;
    private StockStatus stockStatus;
    private String stockStatusLabel;
    private LocalDateTime createdAt;
}