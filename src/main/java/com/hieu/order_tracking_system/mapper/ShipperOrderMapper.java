package com.hieu.order_tracking_system.mapper;


import com.hieu.order_tracking_system.dto.response.ShipperOrderRes;
import com.hieu.order_tracking_system.entity.OrderEntity;
import com.hieu.order_tracking_system.entity.Payment;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ShipperOrderMapper {
    public ShipperOrderRes toRes(OrderEntity order, List<Payment> payments) {
        ShipperOrderRes res = new ShipperOrderRes();
        res.setOrderId(order.getId());
        res.setOrderCode(order.getOrderCode());
        res.setTrackingNumber(order.getTrackingNumber());

        if (order.getOrderStatus() != null) {
            res.setOrderStatus(order.getOrderStatus().name());
        }

        res.setRecipientName(order.getRecipientName());
        res.setRecipientPhone(order.getRecipientPhone());
        res.setFullAddress(order.getShippingDetail() + ", " + order.getShippingWardCommune() + ", " + order.getShippingProvinceCity());
        res.setGrandTotal(order.getGrandTotal());

        if (payments != null && !payments.isEmpty()) {
            Payment p = payments.getFirst();
            if (p.getPaymentMethod() != null) res.setPaymentMethod(p.getPaymentMethod().name());
            if (p.getPaymentStatus() != null) res.setPaymentStatus(p.getPaymentStatus().name());
        }

        return res;
    }
}
