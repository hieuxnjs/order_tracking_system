package com.hieu.order_tracking_system.service.impl;

import com.hieu.order_tracking_system.dto.request.UpdateCartItemReq;
import com.hieu.order_tracking_system.dto.response.CartItemResponse;
import com.hieu.order_tracking_system.dto.response.CartResponse;
import com.hieu.order_tracking_system.entity.CartItem;
import com.hieu.order_tracking_system.exception.AppException;
import com.hieu.order_tracking_system.exception.ErrorCode;
import com.hieu.order_tracking_system.mapper.CartMapper;
import com.hieu.order_tracking_system.respository.CartItemRepo;
import com.hieu.order_tracking_system.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CartServiceImp implements CartService {
    private final CartItemRepo cartItemRepo;
    private final CartMapper cartMapper;

    @Override
    public CartResponse getUserCart(String email) {
        List<CartItem> cartItems = cartItemRepo.findCartItemsByUserEmail(email);

        CartResponse cartResponse = new CartResponse();
        List<CartItemResponse> itemResponses = new ArrayList<>();
        BigDecimal totalCartValue = BigDecimal.ZERO;
        String cartId = null;

        for (CartItem item : cartItems) {
            if (cartId == null) {
                cartId = item.getCart().getId();
            }
            CartItemResponse itemResponse = cartMapper.toCartItemResponse(item);
            totalCartValue = totalCartValue.add(itemResponse.getSubtotal());

            itemResponses.add(itemResponse);
        }

        cartResponse.setCartId(cartId);
        cartResponse.setItems(itemResponses);
        cartResponse.setTotalCartValue(totalCartValue);

        return cartResponse;
    }

    @Override
    public void updateCartItemQuantity(String email, UpdateCartItemReq request) {


        Optional<CartItem> cartItemOpt = cartItemRepo.findByIdItemAndUserEmail(request.getCartItemId(), email);
        if (!cartItemOpt.isPresent()) {
            throw new AppException(ErrorCode.NOT_FOUND);
        }

        CartItem cartItem = cartItemOpt.get();

        if (request.getQuantity() == 0) {
            cartItem.setDeleted(true);
            cartItemRepo.save(cartItem);
            return;
        }

        Integer stock = cartItem.getProductVariant().getInventory().getQuantityInStock();

        if (request.getQuantity() > stock) {
            throw new AppException(ErrorCode.OUT_OF_STOCK);
        }


        cartItem.setQuantity(request.getQuantity());
        cartItemRepo.save(cartItem);
    }

}
