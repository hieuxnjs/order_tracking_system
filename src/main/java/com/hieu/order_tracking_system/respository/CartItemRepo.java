package com.hieu.order_tracking_system.respository;

import com.hieu.order_tracking_system.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CartItemRepo extends JpaRepository<CartItem, String> {


    @Query("SELECT ci FROM CartItem ci " +
            "JOIN FETCH ci.cart c " +
            "JOIN FETCH ci.productVariant pv " +
            "JOIN FETCH pv.product p " +
            "JOIN FETCH pv.inventory i " +
            "WHERE c.user.email = :email " +
            "AND ci.deleted = false " +
            "AND c.deleted = false")
    List<CartItem> findCartItemsByUserEmail(@Param("email") String email);

    @Query("SELECT ci FROM CartItem ci " +
            "JOIN FETCH ci.cart c " +
            "JOIN FETCH ci.productVariant pv " +
            "JOIN FETCH pv.inventory i " +
            "WHERE ci.id = :cartItemId " +
            "AND c.user.email = :email " +
            "AND ci.deleted = false")
    Optional<CartItem> findByIdItemAndUserEmail(@Param("cartItemId") String cartItemId, @Param("email") String email);

    @Query("SELECT ci FROM CartItem ci " +
            "JOIN FETCH ci.cart c " +
            "JOIN FETCH ci.productVariant pv " +
            "JOIN FETCH pv.product p " +
            "WHERE ci.id IN :cartItemIds " +
            "AND c.user.email = :email " +
            "AND ci.deleted = false")
    List<CartItem> findByIdItemsAndUserEmail(@Param("cartItemIds") List<String> cartItemIds, @Param("email") String email);
}
