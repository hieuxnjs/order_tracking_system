package com.hieu.order_tracking_system.mapper;

import com.hieu.order_tracking_system.dto.response.*;
import com.hieu.order_tracking_system.entity.Order;
import com.hieu.order_tracking_system.entity.OrderItem;
import com.hieu.order_tracking_system.entity.Payment;
import com.hieu.order_tracking_system.entity.TrackingLog;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(config = BaseMapperConfig.class)
public interface OrderMapper {

    OrderSummaryResponse toSummaryResponse(Order order);

    @Mapping(target = "productVariantId", source = "productVariant.id")
    OrderItemResponse toOrderItemResponse(OrderItem item);

    PaymentResponse toPaymentResponse(Payment payment);

    @Mapping(target = "actorName", expression = "java(log.getActor() != null ? log.getActor().getFullName() : \"Hệ thống\")")
    @Mapping(target = "actorRole", expression = "java(log.getActor() != null ? log.getActor().getRole().name() : \"SYSTEM\")")
    TrackingLogResponse toTrackingLogResponse(TrackingLog log);

    @Mapping(target = "id", source = "order.id")
    @Mapping(target = "createdAt", source = "order.createdAt")
    @Mapping(target = "updatedAt", source = "order.updatedAt")
    @Mapping(target = "userId", source = "order.user.id")
    @Mapping(target = "customerEmail", source = "order.user.email")
    @Mapping(target = "carrierName", expression = "java(order.getCarrierCode() != null ? order.getCarrierCode().getDisplayName() : null)")
    @Mapping(target = "discountCouponCode", source = "order.discountCoupon.code")
    @Mapping(target = "freeshipCouponCode", source = "order.freeshipCoupon.code")
    @Mapping(target = "items", source = "order.items")
    @Mapping(target = "payment", source = "payment")
    @Mapping(target = "trackingLogs", source = "trackingLogs")
    OrderDetailResponse toDetailResponse(Order order, Payment payment, List<TrackingLog> trackingLogs);
}