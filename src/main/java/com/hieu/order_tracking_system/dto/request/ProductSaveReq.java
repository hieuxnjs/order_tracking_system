package com.hieu.order_tracking_system.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;

@Getter
@Setter
public class ProductSaveReq implements Serializable {
    // tt product
    private String productId;
    private String productName;
    private String description;
    private Integer weightGram;
    private String categoryId;

    // tt vảiant và inventory
    private String variantName;
    private String sku;
    private BigDecimal price;
    private Integer quantityInStock;
    private String warehouseLocation;
}
