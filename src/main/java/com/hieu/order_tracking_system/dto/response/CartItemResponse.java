package com.hieu.order_tracking_system.dto.response;

import com.hieu.order_tracking_system.enums.StockStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CartItemResponse implements Serializable {
    private String cartItemId;
    private String productVariantId;
    private String productName;
    private String variantName;
    private String sku;
    private BigDecimal unitPrice;
    private Integer quantityInCart;
    private Integer quantityInStock;
    private StockStatus stockStatus;
    private BigDecimal subtotal;
}
