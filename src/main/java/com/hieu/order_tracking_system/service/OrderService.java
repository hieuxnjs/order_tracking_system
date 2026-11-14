package com.hieu.order_tracking_system.service;

import com.hieu.order_tracking_system.dto.request.DeliveryConfirmReq;
import com.hieu.order_tracking_system.dto.request.DeliveryStatusReq;
import com.hieu.order_tracking_system.dto.request.OrderSummaryReq;
import com.hieu.order_tracking_system.dto.request.PlaceOrderReq;
import com.hieu.order_tracking_system.dto.response.*;
import jakarta.servlet.http.HttpServletResponse;

public interface OrderService {
    OrderSummaryRes calculateOrderSummary(String email, OrderSummaryReq request);
    PlaceOrderRes placeOrder(String email, PlaceOrderReq request);
    OrderTrackingDetailRes getOrderTrackingDetails(String orderId, String userEmail);
    OrderDashboardStatRes getDashboardStats();
    PageResponse<OrderAdminListRes> getAdminOrders(int page, int size);
    void exportOrdersToExcel(HttpServletResponse response);
    OrderConfirmStatRes getConfirmationStats();
    PageResponse<OrderConfirmListRes> getPendingOrders(int page, int size);
    void confirmOrder(String orderId, String actionByUserId);
    void rejectOrder(String orderId, String actionByUserId);
    ShipperOrderRes getOrderForShipper(String scanCode);
    void updateDeliveryStatus(String orderId, DeliveryStatusReq req, String shipperEmail);
    void completeDelivery(String orderId, DeliveryConfirmReq req, String shipperEmail);
}
