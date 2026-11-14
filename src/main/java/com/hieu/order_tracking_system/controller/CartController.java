package com.hieu.order_tracking_system.controller;

import com.hieu.order_tracking_system.dto.request.UpdateCartItemReq;
import com.hieu.order_tracking_system.dto.response.BaseResponse;
import com.hieu.order_tracking_system.dto.response.CartResponse;
import com.hieu.order_tracking_system.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/v1/carts")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @PreAuthorize("hasRole('BUYER')")
    @GetMapping("/my-cart")
    public ResponseEntity<BaseResponse<CartResponse>> getUerCart(Principal principal) {

        String userEmail = principal.getName();
        CartResponse response = cartService.getUserCart(userEmail);

        return ResponseEntity.ok(BaseResponse.success(response, "Lấy thông tin giỏ hàng thành công"));
    }


    @PreAuthorize("hasRole('BUYER')")
    @PatchMapping("/items/quantity")
    public ResponseEntity<BaseResponse<String>> updateItemQuantity(@Valid @RequestBody UpdateCartItemReq request, Principal principal) {
        String userEmail = principal.getName();
        cartService.updateCartItemQuantity(userEmail, request);
        return ResponseEntity.ok(BaseResponse.success(null, "Cập nhật giỏ hàng thành công"));
    }
}
