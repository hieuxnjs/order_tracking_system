package com.hieu.order_tracking_system.repository;

import com.hieu.order_tracking_system.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, String>, JpaSpecificationExecutor<Product> {

    Optional<Product> findByIdAndDeletedFalse(String id);

    boolean existsByCategoryIdAndDeletedFalse(String categoryId);

    // 1 câu SQL duy nhất lấy Product + Category + Variants cho màn chi tiết (triệt tiêu N+1)
    @Query("""
            SELECT DISTINCT p FROM Product p
            LEFT JOIN FETCH p.category
            LEFT JOIN FETCH p.variants
            WHERE p.id = :id
              AND p.deleted = false
            """)
    Optional<Product> findActiveByIdWithCategoryAndVariants(@Param("id") String id);

    @Query("""
            SELECT p FROM Product p
            LEFT JOIN FETCH p.category
            WHERE p.id = :id
              AND p.deleted = false
            """)
    Optional<Product> findActiveByIdWithCategory(@Param("id") String id);
}
