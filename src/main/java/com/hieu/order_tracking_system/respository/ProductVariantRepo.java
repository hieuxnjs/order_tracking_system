package com.hieu.order_tracking_system.respository;

import com.hieu.order_tracking_system.entity.ProductVariant;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Optional;

@Repository
public interface ProductVariantRepo extends JpaRepository<ProductVariant, String> {

    @Query(value = "SELECT v FROM ProductVariant v " +
            "JOIN FETCH v.product p " +
            "LEFT JOIN FETCH p.category c " +
            "LEFT JOIN FETCH v.inventory i " +
            "WHERE v.deleted = false",
            countQuery = "SELECT COUNT(v) FROM ProductVariant v WHERE v.deleted = false")
    Page<ProductVariant> findAllVariantsForAdmin(Pageable pageable);


    @Query("SELECT v FROM ProductVariant v " +
            "JOIN FETCH v.product p " +
            "LEFT JOIN FETCH p.category c " +
            "LEFT JOIN FETCH v.inventory i " +
            "WHERE v.deleted = false")
    Slice<ProductVariant> findAllVariantsForExport(Pageable pageable);


    @Query("SELECT v FROM ProductVariant v " +
            "JOIN FETCH v.product p " +
            "LEFT JOIN FETCH p.category c " +
            "LEFT JOIN FETCH v.inventory i " +
            "WHERE v.id = :id AND v.deleted = false")
    Optional<ProductVariant> findByIdWithDetails(String id);


    @Query("SELECT SUM(v.price * i.quantityInStock) FROM ProductVariant v JOIN v.inventory i WHERE v.deleted = false")
    BigDecimal sumTotalInventoryValue();


    @Query("SELECT COUNT(v) FROM ProductVariant v JOIN v.inventory i WHERE v.deleted = false AND i.quantityInStock < 10 AND i.quantityInStock > 0")
    long countLowStockVariants();

    @Query(value = "SELECT v FROM ProductVariant v " +
            "JOIN FETCH v.product p " +
            "LEFT JOIN FETCH p.category c " +
            "LEFT JOIN FETCH v.inventory i " +
            "WHERE v.deleted = false",
            countQuery = "SELECT COUNT(v) FROM ProductVariant v WHERE v.deleted = false")
    Page<ProductVariant> findFeaturedVariants(Pageable pageable);

    @Query(value = "SELECT v FROM ProductVariant v " +
            "JOIN FETCH v.product p " +
            "LEFT JOIN FETCH p.category c " +
            "LEFT JOIN FETCH v.inventory i " +
            "WHERE v.deleted = false AND " +
            "(LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(v.variantName) LIKE LOWER(CONCAT('%', :keyword, '%')))",
            countQuery = "SELECT COUNT(v) FROM ProductVariant v " +
                         "JOIN v.product p " +
                         "WHERE v.deleted = false AND " +
                         "(LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(v.variantName) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<ProductVariant> searchVariantsForStorefront(@Param("keyword") String keyword, Pageable pageable);
}
