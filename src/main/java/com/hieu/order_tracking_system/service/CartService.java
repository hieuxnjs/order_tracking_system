package com.hieu.order_tracking_system.service;

import com.hieu.order_tracking_system.dto.request.AddToCartRequest;
import com.hieu.order_tracking_system.dto.request.CheckoutPreviewRequest;
import com.hieu.order_tracking_system.dto.request.UpdateCartItemRequest;
import com.hieu.order_tracking_system.dto.response.CartResponse;
import com.hieu.order_tracking_system.dto.response.CheckoutPreviewResponse;

public interface CartService {
    CartResponse getMyCart();
    CartResponse addToCart(AddToCartRequest request);
    CartResponse updateCartItemQuantity(String cartItemId, UpdateCartItemRequest request);
    CartResponse removeCartItem(String cartItemId);
    void clearMyCart();
    CheckoutPreviewResponse previewCheckout(CheckoutPreviewRequest request);
}