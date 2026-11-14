package com.hieu.order_tracking_system.mapper;

import com.hieu.order_tracking_system.dto.response.OrderConfirmListRes;
import com.hieu.order_tracking_system.entity.OrderEntity;
import com.hieu.order_tracking_system.entity.OrderItem;
import com.hieu.order_tracking_system.entity.Payment;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class OrderConfirmMapper {
    public OrderConfirmListRes toRes(OrderEntity order, List<OrderItem> items, List<Payment> payments) {
        OrderConfirmListRes res = new OrderConfirmListRes();
        res.setOrderId(order.getId());
        res.setOrderCode(order.getOrderCode());
        res.setCreatedAt(order.getCreatedAt());
        res.setGrandTotal(order.getGrandTotal());

        if (order.getUser() != null) {
            res.setCustomerName(order.getUser().getFullName());
        }

        res.setFullAddress(order.getShippingDetail() + ", " + order.getShippingWardCommune() + ", " + order.getShippingProvinceCity());

        if (payments != null && !payments.isEmpty()) {
            Payment p = payments.getFirst();
            if (p.getPaymentMethod() != null) {
                res.setPaymentMethod(p.getPaymentMethod().name());
            }
            if (p.getPaymentStatus() != null) {
                res.setPaymentStatus(p.getPaymentStatus().name());
            }
        } else {
            res.setPaymentMethod("COD");
            res.setPaymentStatus("UNPAID");
        }

        List<OrderConfirmListRes.OrderItemConfirmRes> itemResList = new ArrayList<>();
        if (items != null) {
            for (OrderItem item : items) {
                itemResList.add(extractOrderItemConfirmRes(item));
            }
        }

        res.setItems(itemResList);
        res.setStockSufficient(true);

        return res;
    }

    private OrderConfirmListRes.OrderItemConfirmRes extractOrderItemConfirmRes(OrderItem item) {
        OrderConfirmListRes.OrderItemConfirmRes iRes = new OrderConfirmListRes.OrderItemConfirmRes();
        iRes.setProductName(item.getProductName());
        iRes.setVariantName(item.getVariantName());
        iRes.setUnitPrice(item.getUnitPrice());
        iRes.setQuantityOrdered(item.getQuantity());

        int currentStock = 0;
        if (item.getProductVariant() != null && item.getProductVariant().getInventory() != null) {
            currentStock = item.getProductVariant().getInventory().getQuantityInStock();
        }
        iRes.setCurrentStock(currentStock);
        iRes.setEnough(true);

        return iRes;
    }
}
