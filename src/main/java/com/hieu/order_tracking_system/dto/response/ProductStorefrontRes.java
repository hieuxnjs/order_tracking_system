package com.hieu.order_tracking_system.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;

@Getter
@Setter
public class ProductStorefrontRes implements Serializable {
    private String variantId;
    private String productId;
    private String fullName;
    private String categoryName;
    private BigDecimal price;
    private boolean inStock;
}
