package com.hieu.order_tracking_system.mapper;

import com.hieu.order_tracking_system.entity.CartItem;
import com.hieu.order_tracking_system.entity.OrderEntity;
import com.hieu.order_tracking_system.entity.OrderItem;
import com.hieu.order_tracking_system.entity.ProductVariant;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class OrderItemMapper {
    public OrderItem toOrderItem(CartItem cartItem, OrderEntity order) {
        ProductVariant variant = cartItem.getProductVariant();

        OrderItem orderItem = new OrderItem();
        orderItem.setOrder(order);
        orderItem.setProductVariant(variant);
        orderItem.setProductName(variant.getProduct().getName());
        orderItem.setVariantName(variant.getVariantName());
        orderItem.setSku(variant.getSku());
        orderItem.setQuantity(cartItem.getQuantity());
        orderItem.setUnitPrice(variant.getPrice());

        BigDecimal quantity = new BigDecimal(cartItem.getQuantity());
        orderItem.setSubtotal(variant.getPrice().multiply(quantity));

        return orderItem;
    }
}
