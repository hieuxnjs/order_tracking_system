package com.hieu.order_tracking_system.mapper;

import com.hieu.order_tracking_system.dto.request.ProductVariantCreateRequest;
import com.hieu.order_tracking_system.dto.request.ProductVariantUpdateRequest;
import com.hieu.order_tracking_system.dto.response.ProductVariantResponse;
import com.hieu.order_tracking_system.entity.ProductVariant;
import com.hieu.order_tracking_system.enums.StockStatus;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import org.springframework.util.StringUtils;

@Mapper(config = BaseMapperConfig.class)
public interface ProductVariantMapper {

    @Mapping(target = "sku", expression = "java(request.getSku().trim().toUpperCase())")
    @Mapping(target = "product", ignore = true)
    ProductVariant toEntity(ProductVariantCreateRequest request);

    @Mapping(target = "sku", expression = "java(request.getSku().trim().toUpperCase())")
    @Mapping(target = "product", ignore = true)
    @Mapping(target = "quantityInStock", ignore = true) // Không ghi đè tồn kho qua API sửa thông tin
    void updateEntity(@MappingTarget ProductVariant entity, ProductVariantUpdateRequest request);

    @Mapping(target = "productId", source = "product.id")
    @Mapping(target = "stockStatus", expression = "java(resolveStockStatus(entity))")
    @Mapping(target = "stockStatusLabel", expression = "java(resolveStockStatus(entity).getLabel())")
    @Mapping(target = "displayImageUrl", source = "entity", qualifiedByName = "resolveDisplayImageUrl")
    ProductVariantResponse toResponse(ProductVariant entity);

    default StockStatus resolveStockStatus(ProductVariant entity) {
        if (entity == null) {
            return StockStatus.OUT_OF_STOCK;
        }
        boolean isActive = Boolean.FALSE.equals(entity.getDeleted());
        return StockStatus.fromStock(entity.getQuantityInStock(), isActive);
    }

    @Named("resolveDisplayImageUrl")
    default String resolveDisplayImageUrl(ProductVariant entity) {
        if (entity == null) {
            return null;
        }
        if (StringUtils.hasText(entity.getImageUrl())) {
            return entity.getImageUrl();
        }
        return entity.getProduct() != null ? entity.getProduct().getImageUrl() : null;
    }
}