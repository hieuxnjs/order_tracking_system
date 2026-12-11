package com.hieu.order_tracking_system.mapper;

import com.hieu.order_tracking_system.dto.response.PaymentDetailResponse;
import com.hieu.order_tracking_system.entity.Payment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = BaseMapperConfig.class)
public interface PaymentMapper {

    @Mapping(target = "orderId", source = "order.id")
    @Mapping(target = "orderCode", source = "order.orderCode")
    @Mapping(target = "orderStatus", source = "order.orderStatus")
    @Mapping(target = "customerEmail", source = "order.user.email")
    @Mapping(target = "customerName", source = "order.user.fullName")
    PaymentDetailResponse toDetailResponse(Payment payment);
}