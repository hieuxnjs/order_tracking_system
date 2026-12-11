package com.hieu.order_tracking_system.service;

import com.hieu.order_tracking_system.dto.request.*;
import com.hieu.order_tracking_system.dto.response.OrderDetailResponse;
import com.hieu.order_tracking_system.dto.response.OrderSummaryResponse;
import com.hieu.order_tracking_system.dto.response.PageResponse;
import com.hieu.order_tracking_system.enums.CarrierCode;
import com.hieu.order_tracking_system.enums.OrderStatus;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;

public interface OrderService {
    OrderDetailResponse createOrder(CreateOrderRequest request);
    PageResponse<OrderSummaryResponse> getMyOrders(OrderStatus status, Pageable pageable);
    PageResponse<OrderSummaryResponse> searchOrders(
            String keyword,
            OrderStatus status,
            CarrierCode carrierCode,
            LocalDateTime fromDate,
            LocalDateTime toDate,
            Pageable pageable
    );
    OrderDetailResponse getOrderDetail(String orderId);
    OrderDetailResponse trackOrderByTrackingNumber(String trackingNumber);
    OrderDetailResponse updateOrderStatus(String orderId, UpdateOrderStatusRequest request);
    OrderDetailResponse cancelMyOrder(String orderId, CancelOrderRequest request);
    OrderDetailResponse handlePaymentWebhook(PaymentWebhookRequest request);
}
