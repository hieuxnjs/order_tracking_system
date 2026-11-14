package com.hieu.order_tracking_system.mapper;

import com.hieu.order_tracking_system.dto.PricingResult;
import com.hieu.order_tracking_system.dto.response.OrderSummaryRes;
import com.hieu.order_tracking_system.dto.response.PlaceOrderRes;
import com.hieu.order_tracking_system.entity.OrderEntity;
import org.springframework.stereotype.Component;

@Component
public class OrderMapper {

    //dto OrderSummary
    public OrderSummaryRes toOrderSummaryRes(PricingResult pricing) {
        OrderSummaryRes res = new OrderSummaryRes();
        res.setSubtotal(pricing.getSubtotal());
        res.setDiscountAmount(pricing.getDiscountAmount());
        res.setShippingFee(pricing.getShippingFee());
        res.setGrandTotal(pricing.getGrandTotal());
        return res;
    }

    //map OrderEntity ->  dto PlaceOrder
    public PlaceOrderRes toPlaceOrderRes(OrderEntity order) {
        PlaceOrderRes res = new PlaceOrderRes();
        res.setOrderId(order.getId());
        res.setOrderCode(order.getOrderCode());
        res.setGrandTotal(order.getGrandTotal());
        res.setOrderStatus(order.getOrderStatus().name());
        return res;
    }
}
