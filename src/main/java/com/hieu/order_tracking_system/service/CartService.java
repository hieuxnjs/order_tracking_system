package com.hieu.order_tracking_system.service;

import com.hieu.order_tracking_system.dto.request.UpdateCartItemReq;
import com.hieu.order_tracking_system.dto.response.CartResponse;

public interface CartService {
    CartResponse getUserCart(String email);

    void updateCartItemQuantity(String email, UpdateCartItemReq request);
}
