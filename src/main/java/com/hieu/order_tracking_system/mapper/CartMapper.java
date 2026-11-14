package com.hieu.order_tracking_system.mapper;

import com.hieu.order_tracking_system.dto.response.CartItemResponse;
import com.hieu.order_tracking_system.entity.CartItem;
import com.hieu.order_tracking_system.entity.ProductVariant;
import com.hieu.order_tracking_system.enums.StockStatus;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class CartMapper {
    private final ModelMapper modelMapper;

    public CartItemResponse toCartItemResponse(CartItem item) {
        CartItemResponse response = modelMapper.map(item, CartItemResponse.class);

        ProductVariant variant = item.getProductVariant();
        Integer stock = variant.getInventory().getQuantityInStock();
        Integer cartQuantity = item.getQuantity();

        response.setCartItemId(item.getId());
        response.setProductVariantId(variant.getId());
        response.setProductName(variant.getProduct().getName());
        response.setVariantName(variant.getVariantName());
        response.setSku(variant.getSku());
        response.setUnitPrice(variant.getPrice());
        response.setQuantityInCart(cartQuantity);
        response.setQuantityInStock(stock);

        if (stock == 0) {
            response.setStockStatus(StockStatus.OUT_OF_STOCK);
        } else if (stock < cartQuantity) {
            response.setStockStatus(StockStatus.LIMITED_STOCK);
        } else {
            response.setStockStatus(StockStatus.IN_STOCK);
        }

        BigDecimal subtotal = variant.getPrice().multiply(new BigDecimal(cartQuantity));
        response.setSubtotal(subtotal);

        return response;
    }
}
