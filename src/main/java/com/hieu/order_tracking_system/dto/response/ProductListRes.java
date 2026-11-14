package com.hieu.order_tracking_system.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;

@Getter
@Setter
public class ProductListRes implements Serializable {
    private String variantId;
    private String productId;
    private String name; // sp+ variant
    private String sku;
    private String categoryName;
    private String categoryId;
    private BigDecimal price;
    private Integer quantityInStock;
    private Integer weightGram;
    private String status;
    private String description;
}
