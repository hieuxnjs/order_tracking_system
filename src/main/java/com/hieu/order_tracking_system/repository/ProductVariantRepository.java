package com.hieu.order_tracking_system.repository;

import com.hieu.order_tracking_system.entity.ProductVariant;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ProductVariantRepository extends JpaRepository<ProductVariant, String> {

    // Kiểm tra trùng SKU toàn bảng vì ràng buộc UNIQUE uk_variants_sku áp dụng cho mọi dòng
    boolean existsBySkuIgnoreCase(String sku);

    boolean existsBySkuIgnoreCaseAndIdNot(String sku, String id);

    @Query("""
            SELECT pv FROM ProductVariant pv
            JOIN FETCH pv.product p
            WHERE pv.id = :id
              AND pv.deleted = false
              AND p.deleted = false
            """)
    Optional<ProductVariant> findActiveByIdWithProduct(@Param("id") String id);

    @Query("""
            SELECT pv FROM ProductVariant pv
            JOIN FETCH pv.product p
            WHERE pv.product.id = :productId
              AND pv.deleted = false
              AND p.deleted = false
            ORDER BY pv.price ASC, pv.createdAt ASC
            """)
    List<ProductVariant> findActiveByProductIdWithProduct(@Param("productId") String productId);

    // Batch query lấy variants cho cả 1 trang Product (1 câu SQL thay vì N câu query)
    @Query("""
            SELECT pv FROM ProductVariant pv
            WHERE pv.product.id IN :productIds
              AND pv.deleted = false
            """)
    List<ProductVariant> findAllActiveByProductIdIn(@Param("productIds") Collection<String> productIds);

    // Pessimistic Lock đơn lẻ (dùng cho Admin nhập/xuất kho tránh đụng độ Checkout)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT pv FROM ProductVariant pv
            JOIN FETCH pv.product p
            WHERE pv.id = :id
              AND pv.deleted = false
              AND p.deleted = false
            """)
    Optional<ProductVariant> findActiveByIdForUpdate(@Param("id") String id);

    // Pessimistic Lock theo lô đã sort theo ID để chống Deadlock khi Checkout nhiều sản phẩm
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT pv FROM ProductVariant pv
            JOIN FETCH pv.product p
            WHERE pv.id IN :ids
              AND pv.deleted = false
              AND p.deleted = false
            ORDER BY pv.id ASC
            """)
    List<ProductVariant> findAllActiveByIdInForUpdate(@Param("ids") Collection<String> ids);

    @Modifying
    @Query("""
            UPDATE ProductVariant pv
            SET pv.deleted = true,
                pv.updatedAt = :now,
                pv.updatedBy = :updatedBy
            WHERE pv.product.id = :productId
              AND pv.deleted = false
            """)
    int softDeleteAllByProductId(@Param("productId") String productId,
                                 @Param("now") LocalDateTime now,
                                 @Param("updatedBy") String updatedBy);

    @Query(
            value = """
                SELECT pv FROM ProductVariant pv
                JOIN FETCH pv.product p
                LEFT JOIN FETCH p.category c
                WHERE pv.deleted = false
                  AND p.deleted = false
                  AND (:categoryId IS NULL OR c.id = :categoryId)
                  AND (:inStockOnly = false OR pv.quantityInStock > 0)
                """,
            countQuery = """
                SELECT COUNT(pv) FROM ProductVariant pv
                JOIN pv.product p
                LEFT JOIN p.category c
                WHERE pv.deleted = false
                  AND p.deleted = false
                  AND (:categoryId IS NULL OR c.id = :categoryId)
                  AND (:inStockOnly = false OR pv.quantityInStock > 0)
                """
    )
    Page<ProductVariant> findActiveForExport(@Param("categoryId") String categoryId,
                                             @Param("inStockOnly") boolean inStockOnly,
                                             Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT pv FROM ProductVariant pv
        WHERE pv.id IN :ids
        ORDER BY pv.id ASC
        """)
    List<ProductVariant> findAllByIdInForUpdate(@Param("ids") Collection<String> ids);
}