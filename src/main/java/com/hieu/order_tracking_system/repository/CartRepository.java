package com.hieu.order_tracking_system.repository;

import com.hieu.order_tracking_system.entity.Cart;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CartRepository extends JpaRepository<Cart, String> {
    Optional<Cart> findByUserIdAndDeletedFalse(String userId);
}
