package com.hieu.order_tracking_system.repository;

import com.hieu.order_tracking_system.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, String> {

    // FETCH JOIN 1 lần lấy đủ Variant + Product, triệt tiêu N+1 Query
    @Query("""
            SELECT ci FROM CartItem ci
            JOIN FETCH ci.productVariant pv
            JOIN FETCH pv.product p
            WHERE ci.cart.id = :cartId
              AND ci.deleted = false
            ORDER BY ci.createdAt DESC
            """)
    List<CartItem> findActiveItemsWithProductByCartId(@Param("cartId") String cartId);

    // KHÔNG lọc deleted = false để tái sử dụng bản ghi cũ khi user thêm lại cùng variant
    Optional<CartItem> findByCartIdAndProductVariantId(String cartId, String productVariantId);

    // Kiểm tra quyền sở hữu (cart.user.id = userId) đồng thời fetch variant + product
    @Query("""
            SELECT ci FROM CartItem ci
            JOIN FETCH ci.productVariant pv
            JOIN FETCH pv.product p
            JOIN ci.cart c
            WHERE ci.id = :itemId
              AND c.user.id = :userId
              AND ci.deleted = false
            """)
    Optional<CartItem> findActiveByIdAndUserIdWithProduct(@Param("itemId") String itemId,
                                                          @Param("userId") String userId);

    @Modifying
    @Query("""
            UPDATE CartItem ci
            SET ci.deleted = true,
                ci.updatedAt = :now,
                ci.updatedBy = :updatedBy
            WHERE ci.cart.id = :cartId
              AND ci.deleted = false
            """)
    int softDeleteAllByCartId(@Param("cartId") String cartId,
                              @Param("now") LocalDateTime now,
                              @Param("updatedBy") String updatedBy);

    @Query("""
        SELECT ci FROM CartItem ci
        JOIN FETCH ci.productVariant pv
        JOIN FETCH pv.product p
        JOIN ci.cart c
        WHERE ci.id IN :itemIds
          AND c.user.id = :userId
          AND ci.deleted = false
        ORDER BY ci.createdAt DESC
        """)
    List<CartItem> findActiveItemsByIdsAndUserIdWithProduct(@Param("itemIds") Collection<String> itemIds,
                                                            @Param("userId") String userId);

    @Modifying
    @Query("""
        UPDATE CartItem ci
        SET ci.deleted = true,
            ci.updatedAt = :now,
            ci.updatedBy = :updatedBy
        WHERE ci.id IN :itemIds
          AND ci.cart.id = :cartId
          AND ci.deleted = false
        """)
    int softDeleteByIdsAndCartId(@Param("itemIds") Collection<String> itemIds,
                                 @Param("cartId") String cartId,
                                 @Param("now") LocalDateTime now,
                                 @Param("updatedBy") String updatedBy);
}