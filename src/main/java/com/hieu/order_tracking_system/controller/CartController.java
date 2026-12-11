package com.hieu.order_tracking_system.controller;

import com.hieu.order_tracking_system.dto.request.AddToCartRequest;
import com.hieu.order_tracking_system.dto.request.CheckoutPreviewRequest;
import com.hieu.order_tracking_system.dto.request.UpdateCartItemRequest;
import com.hieu.order_tracking_system.dto.response.BaseResponse;
import com.hieu.order_tracking_system.dto.response.CartResponse;
import com.hieu.order_tracking_system.dto.response.CheckoutPreviewResponse;
import com.hieu.order_tracking_system.service.CartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/cart")
@RequiredArgsConstructor
@Tag(name = "Cart Management", description = "Quản lý giỏ hàng của người mua")
public class CartController {

    private final CartService cartService;

    @GetMapping
    @Operation(summary = "Xem chi tiết giỏ hàng hiện tại")
    public ResponseEntity<BaseResponse<CartResponse>> getMyCart() {
        return ResponseEntity.ok(BaseResponse.ok(cartService.getMyCart()));
    }

    @PostMapping("/items")
    @Operation(summary = "Thêm biến thể sản phẩm vào giỏ hàng")
    public ResponseEntity<BaseResponse<CartResponse>> addToCart(
            @Valid @RequestBody AddToCartRequest request) {
        return ResponseEntity.ok(
                BaseResponse.ok(cartService.addToCart(request), "Đã thêm sản phẩm vào giỏ hàng")
        );
    }

    @PutMapping("/items/{cartItemId}")
    @Operation(summary = "Cập nhật số lượng sản phẩm trong giỏ hàng")
    public ResponseEntity<BaseResponse<CartResponse>> updateCartItemQuantity(
            @PathVariable String cartItemId,
            @Valid @RequestBody UpdateCartItemRequest request) {
        return ResponseEntity.ok(
                BaseResponse.ok(
                        cartService.updateCartItemQuantity(cartItemId, request),
                        "Cập nhật số lượng thành công"
                )
        );
    }

    @DeleteMapping("/items/{cartItemId}")
    @Operation(summary = "Xóa một sản phẩm khỏi giỏ hàng")
    public ResponseEntity<BaseResponse<CartResponse>> removeCartItem(
            @PathVariable String cartItemId) {
        return ResponseEntity.ok(
                BaseResponse.ok(cartService.removeCartItem(cartItemId), "Đã xóa sản phẩm khỏi giỏ hàng")
        );
    }

    @DeleteMapping("/items")
    @Operation(summary = "Xóa toàn bộ sản phẩm trong giỏ hàng")
    public ResponseEntity<BaseResponse<Void>> clearMyCart() {
        cartService.clearMyCart();
        return ResponseEntity.ok(BaseResponse.ok(null, "Đã làm trống giỏ hàng"));
    }

    @PostMapping("/checkout-preview")
    @Operation(summary = "Xem trước thông tin thanh toán cho các sản phẩm đã chọn trong giỏ hàng")
    public ResponseEntity<BaseResponse<CheckoutPreviewResponse>> previewCheckout(
            @Valid @RequestBody CheckoutPreviewRequest request) {
        return ResponseEntity.ok(
                BaseResponse.ok(cartService.previewCheckout(request), "Lấy thông tin thanh toán thành công")
        );
    }
}
