package com.hieu.order_tracking_system.mapper;

import com.hieu.order_tracking_system.dto.response.ReturnResponse;
import com.hieu.order_tracking_system.entity.Return;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = BaseMapperConfig.class)
public interface ReturnMapper {

    @Mapping(target = "orderId", source = "order.id")
    @Mapping(target = "orderCode", source = "order.orderCode")
    @Mapping(target = "orderStatus", source = "order.orderStatus")
    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "requesterName", source = "user.fullName")
    @Mapping(target = "requesterEmail", source = "user.email")
    ReturnResponse toResponse(Return entity);
}