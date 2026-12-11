package com.hieu.order_tracking_system.mapper;

import com.hieu.order_tracking_system.dto.response.ReviewResponse;
import com.hieu.order_tracking_system.entity.Review;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = BaseMapperConfig.class)
public interface ReviewMapper {

    @Mapping(target = "productId", source = "product.id")
    @Mapping(target = "productName", source = "orderItem.productName")
    @Mapping(target = "orderItemId", source = "orderItem.id")
    @Mapping(target = "variantName", source = "orderItem.variantName")
    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "reviewerName", source = "user.fullName")
    @Mapping(target = "reviewerAvatarUrl", source = "user.avatarUrl")
    ReviewResponse toResponse(Review review);
}