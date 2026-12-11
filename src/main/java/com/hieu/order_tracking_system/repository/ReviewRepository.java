package com.hieu.order_tracking_system.repository;

import com.hieu.order_tracking_system.entity.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ReviewRepository extends JpaRepository<Review, String> {

    // Không lọc deleted vì cột order_item_id có UNIQUE KEY uk_reviews_order_item
    boolean existsByOrderItemId(String orderItemId);

    @Query("""
            SELECT r FROM Review r
            JOIN FETCH r.user
            JOIN FETCH r.product
            JOIN FETCH r.orderItem
            WHERE r.id = :id
              AND r.deleted = false
            """)
    Optional<Review> findActiveByIdWithDetails(@Param("id") String id);

    @Query(
            value = """
                    SELECT r FROM Review r
                    JOIN FETCH r.user
                    JOIN FETCH r.orderItem
                    WHERE r.product.id = :productId
                      AND r.deleted = false
                      AND (:rating IS NULL OR r.rating = :rating)
                    """,
            countQuery = """
                    SELECT COUNT(r) FROM Review r
                    WHERE r.product.id = :productId
                      AND r.deleted = false
                      AND (:rating IS NULL OR r.rating = :rating)
                    """
    )
    Page<Review> findActiveByProductId(@Param("productId") String productId,
                                       @Param("rating") Integer rating,
                                       Pageable pageable);

    @Query(
            value = """
                    SELECT r FROM Review r
                    JOIN FETCH r.product
                    JOIN FETCH r.orderItem
                    WHERE r.user.id = :userId
                      AND r.deleted = false
                    """,
            countQuery = """
                    SELECT COUNT(r) FROM Review r
                    WHERE r.user.id = :userId
                      AND r.deleted = false
                    """
    )
    Page<Review> findActiveByUserId(@Param("userId") String userId, Pageable pageable);

    // Trả về danh sách [rating, count] để tính điểm trung bình và bảng phân bố 1-5 sao trong 1 câu SQL
    @Query("""
            SELECT r.rating, COUNT(r)
            FROM Review r
            WHERE r.product.id = :productId
              AND r.deleted = false
            GROUP BY r.rating
            """)
    List<Object[]> countRatingBreakdownByProductId(@Param("productId") String productId);
}