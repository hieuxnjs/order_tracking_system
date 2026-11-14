package com.hieu.order_tracking_system.mapper;

import com.hieu.order_tracking_system.dto.response.OrderTrackingDetailRes;
import com.hieu.order_tracking_system.entity.OrderEntity;
import com.hieu.order_tracking_system.entity.OrderItem;
import com.hieu.order_tracking_system.entity.Payment;
import com.hieu.order_tracking_system.entity.TrackingLog;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Component
public class OrderTrackingMapper {
    public OrderTrackingDetailRes toDetailRes(OrderEntity order, List<OrderItem> items, List<TrackingLog> logs) {
        OrderTrackingDetailRes res = new OrderTrackingDetailRes();

        // thông tin chung
        res.setOrderId(order.getId());
        res.setOrderCode(order.getOrderCode());
        res.setCurrentStatus(order.getOrderStatus().name());
        res.setTotalAmount(order.getGrandTotal());
        res.setShippingMethod("Standard Express Delivery");

        if (order.getEstimatedDeliveryDate() != null) {
            LocalDateTime estDelivery = order.getEstimatedDeliveryDate().atStartOfDay();
            res.setEstimatedDelivery(estDelivery);
            int days = (int) ChronoUnit.DAYS.between(LocalDateTime.now(), estDelivery);
            res.setDaysRemaining(Math.max(days, 0));
        }

        // danh sách sản phẩm
        res.setItems(mapOrderItems(items));

        // tracking log
        res.setTrackingLogs(mapTrackingLogs(logs));

        if (logs != null && !logs.isEmpty()) {
            TrackingLog newestLog = logs.getFirst();
            res.setCurrentLocation(newestLog.getLocation() != null ? newestLog.getLocation() : newestLog.getDescription());
        }

        // địa chỉ
        res.setShippingAddress(mapShippingAddress(order));

        // thanh toán
        res.setPayment(mapPaymentDetail(order.getPayments()));

        return res;
    }

    // hàm lấy danh sách sản phẩm
    private List<OrderTrackingDetailRes.OrderItemRes> mapOrderItems(List<OrderItem> items) {
        List<OrderTrackingDetailRes.OrderItemRes> itemResList = new ArrayList<>();
        if (items == null) {
            return itemResList;
        }

        for (OrderItem item : items) {
            OrderTrackingDetailRes.OrderItemRes itemRes = new OrderTrackingDetailRes.OrderItemRes();
            itemRes.setProductName(item.getProductName());
            itemRes.setSku(item.getSku());
            itemRes.setVariantName(item.getVariantName());
            itemRes.setUnitPrice(item.getUnitPrice());
            itemRes.setQuantity(item.getQuantity());
            itemResList.add(itemRes);
        }
        return itemResList;
    }

    // hàm lấy tracking log
    private List<OrderTrackingDetailRes.TrackingLogRes> mapTrackingLogs(List<TrackingLog> logs) {
        List<OrderTrackingDetailRes.TrackingLogRes> logResList = new ArrayList<>();
        if (logs == null || logs.isEmpty()) {
            return logResList;
        }

        for (TrackingLog log : logs) {
            OrderTrackingDetailRes.TrackingLogRes logRes = new OrderTrackingDetailRes.TrackingLogRes();
            logRes.setStatus(log.getNewStatus().name());
            logRes.setDescription(log.getDescription());
            logRes.setTimestamp(log.getCreatedAt());

            if (log.getUpdateBy() != null) {
                logRes.setActorName(log.getUpdateBy().getFullName());
            } else {
                logRes.setActorName("SYSTEM");
            }
            logResList.add(logRes);
        }
        return logResList;
    }

    //hàm lấy địa chỉ giao hàng
    private OrderTrackingDetailRes.ShippingAddressRes mapShippingAddress(OrderEntity order) {
        OrderTrackingDetailRes.ShippingAddressRes addressRes = new OrderTrackingDetailRes.ShippingAddressRes();
        addressRes.setRecipientName(order.getRecipientName());
        String fullAddress = order.getShippingDetail() + ", " +
                order.getShippingWardCommune() + ", " +
                order.getShippingProvinceCity();
        addressRes.setFullAddress(fullAddress);
        return addressRes;
    }

    //hàm lấy thông tin thanh toán
    private OrderTrackingDetailRes.PaymentDetailRes mapPaymentDetail(List<Payment> payments) {
        OrderTrackingDetailRes.PaymentDetailRes paymentRes = new OrderTrackingDetailRes.PaymentDetailRes();
        if (payments != null && !payments.isEmpty()) {
            Payment payment = payments.getFirst();
            paymentRes.setMethod(payment.getPaymentMethod().name());
            paymentRes.setPaymentStatus(payment.getPaymentStatus().name());
            paymentRes.setMaskedCardNumber("**** ****");
        } else {
            paymentRes.setMethod("COD");
            paymentRes.setPaymentStatus("UNPAID");
        }
        return paymentRes;
    }
}
