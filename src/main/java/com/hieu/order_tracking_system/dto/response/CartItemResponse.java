package com.hieu.order_tracking_system.dto.response;

import com.hieu.order_tracking_system.enums.StockStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CartItemResponse {
    private String cartItemId;
    private String productId;
    private String productVariantId;
    private String productName;
    private String variantName;
    private String sku;
    private String imageUrl;
    private BigDecimal unitPrice;
    private Integer quantity;
    private BigDecimal lineSubtotal;
    private Integer weightGram;
    private Integer quantityInStock;
    private StockStatus stockStatus;      // IN_STOCK, LOW_STOCK, OUT_OF_STOCK
    private String stockStatusLabel;      // "Còn hàng", "Sắp hết", "Hết hàng"
    private boolean available;            // true nếu đủ hàng cho số lượng khách đang chọn
}