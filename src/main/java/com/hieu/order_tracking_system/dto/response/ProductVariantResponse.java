// ProductVariantResponse.java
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
public class ProductVariantResponse {
    private String id;
    private String productId;
    private String variantName;
    private String sku;
    private BigDecimal price;
    private Integer weightGram;
    private Integer quantityInStock;
    private StockStatus stockStatus;
    private String stockStatusLabel;
    private String imageUrl;         // Ảnh riêng của biến thể (có thể null)
    private String displayImageUrl;  // Ảnh hiển thị (fallback sang ảnh product nếu imageUrl null)
    private LocalDateTime createdAt;
}