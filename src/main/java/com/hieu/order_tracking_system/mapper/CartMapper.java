package com.hieu.order_tracking_system.mapper;

import com.hieu.order_tracking_system.dto.response.CartItemResponse;
import com.hieu.order_tracking_system.entity.CartItem;
import com.hieu.order_tracking_system.entity.ProductVariant;
import com.hieu.order_tracking_system.enums.StockStatus;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;

@Mapper(config = BaseMapperConfig.class)
public interface CartMapper {

    @Mapping(target = "cartItemId", source = "id")
    @Mapping(target = "productId", source = "productVariant.product.id")
    @Mapping(target = "productVariantId", source = "productVariant.id")
    @Mapping(target = "productName", source = "productVariant.product.name")
    @Mapping(target = "variantName", source = "productVariant.variantName")
    @Mapping(target = "sku", source = "productVariant.sku")
    @Mapping(target = "imageUrl", source = "productVariant", qualifiedByName = "resolveImageUrl")
    @Mapping(target = "unitPrice", source = "productVariant.price")
    @Mapping(target = "weightGram", source = "productVariant.weightGram")
    @Mapping(target = "quantityInStock", source = "productVariant.quantityInStock")
    @Mapping(target = "stockStatus", expression = "java(resolveStockStatus(item))")
    @Mapping(target = "stockStatusLabel", expression = "java(resolveStockStatus(item).getLabel())")
    @Mapping(target = "lineSubtotal", expression = "java(calculateLineSubtotal(item))")
    @Mapping(target = "available", expression = "java(isItemAvailable(item))")
    CartItemResponse toCartItemResponse(CartItem item);

    @Named("resolveImageUrl")
    default String resolveImageUrl(ProductVariant variant) {
        if (variant == null) {
            return null;
        }
        if (StringUtils.hasText(variant.getImageUrl())) {
            return variant.getImageUrl();
        }
        return variant.getProduct() != null ? variant.getProduct().getImageUrl() : null;
    }

    default StockStatus resolveStockStatus(CartItem item) {
        if (item == null || item.getProductVariant() == null || item.getProductVariant().getProduct() == null) {
            return StockStatus.OUT_OF_STOCK;
        }
        ProductVariant pv = item.getProductVariant();
        boolean isActive = Boolean.FALSE.equals(pv.getDeleted())
                && Boolean.FALSE.equals(pv.getProduct().getDeleted());
        return StockStatus.fromStock(pv.getQuantityInStock(), isActive);
    }

    default BigDecimal calculateLineSubtotal(CartItem item) {
        if (item == null || item.getProductVariant() == null || item.getProductVariant().getPrice() == null) {
            return BigDecimal.ZERO;
        }
        return item.getProductVariant().getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
    }

    default boolean isItemAvailable(CartItem item) {
        if (resolveStockStatus(item) == StockStatus.OUT_OF_STOCK) {
            return false;
        }
        return item.getProductVariant().getQuantityInStock() >= item.getQuantity();
    }
}