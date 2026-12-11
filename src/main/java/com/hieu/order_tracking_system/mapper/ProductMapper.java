package com.hieu.order_tracking_system.mapper;

import com.hieu.order_tracking_system.dto.request.ProductCreateRequest;
import com.hieu.order_tracking_system.dto.request.ProductUpdateRequest;
import com.hieu.order_tracking_system.dto.response.ProductDetailResponse;
import com.hieu.order_tracking_system.dto.response.ProductSummaryResponse;
import com.hieu.order_tracking_system.entity.Product;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(config = BaseMapperConfig.class)
public interface ProductMapper {

    @Mapping(target = "category", ignore = true)
    @Mapping(target = "variants", ignore = true)
    Product toEntity(ProductCreateRequest request);

    @Mapping(target = "category", ignore = true)
    @Mapping(target = "variants", ignore = true)
    void updateEntity(@MappingTarget Product entity, ProductUpdateRequest request);

    // Các trường minPrice, maxPrice, totalStock được gắn từ batch query trong Service để tránh Lazy/N+1
    @Mapping(target = "categoryId", source = "category.id")
    @Mapping(target = "categoryName", source = "category.name")
    ProductSummaryResponse toSummaryResponse(Product entity);

    @Mapping(target = "categoryId", source = "category.id")
    @Mapping(target = "categoryName", source = "category.name")
    @Mapping(target = "variants", ignore = true)
    ProductDetailResponse toDetailResponse(Product entity);
}