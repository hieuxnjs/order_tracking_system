package com.hieu.order_tracking_system.service.specification;

import com.hieu.order_tracking_system.entity.Product;
import com.hieu.order_tracking_system.entity.ProductVariant;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public final class ProductSpecification {

    private ProductSpecification() {
    }

    public static Specification<Product> filter(
            String keyword,
            String categoryId,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Boolean inStockOnly
    ) {
        return Specification.allOf(
                notDeleted(),
                fetchCategory(),
                hasKeyword(keyword),
                hasCategoryId(categoryId),
                matchesVariantCriteria(minPrice, maxPrice, inStockOnly)
        );
    }

    private static Specification<Product> notDeleted() {
        return (root, query, cb) -> cb.isFalse(root.get("deleted"));
    }

    private static Specification<Product> fetchCategory() {
        return (root, query, cb) -> {
            if (query != null && query.getResultType() != Long.class && query.getResultType() != long.class) {
                root.fetch("category", JoinType.LEFT);
            }
            return cb.conjunction();
        };
    }

    private static Specification<Product> hasKeyword(String keyword) {
        if (!StringUtils.hasText(keyword)) {
            return Specification.unrestricted();
        }
        String pattern = "%" + keyword.trim().toLowerCase() + "%";
        return (root, query, cb) -> cb.or(
                cb.like(cb.lower(root.get("name")), pattern),
                cb.like(cb.lower(root.get("description")), pattern)
        );
    }

    private static Specification<Product> hasCategoryId(String categoryId) {
        if (!StringUtils.hasText(categoryId)) {
            return Specification.unrestricted();
        }
        return (root, query, cb) -> cb.equal(root.get("category").get("id"), categoryId);
    }

    // Gom điều kiện lọc trên ProductVariant vào cùng 1 INNER JOIN để tránh nhân bản JOIN
    private static Specification<Product> matchesVariantCriteria(
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Boolean inStockOnly
    ) {
        boolean filterStock = Boolean.TRUE.equals(inStockOnly);
        if (minPrice == null && maxPrice == null && !filterStock) {
            return Specification.unrestricted();
        }
        return (root, query, cb) -> {
            if (query != null) {
                query.distinct(true);
            }
            Join<Product, ProductVariant> variantJoin = root.join("variants", JoinType.INNER);
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.isFalse(variantJoin.get("deleted")));

            if (minPrice != null) {
                predicates.add(cb.greaterThanOrEqualTo(variantJoin.get("price"), minPrice));
            }
            if (maxPrice != null) {
                predicates.add(cb.lessThanOrEqualTo(variantJoin.get("price"), maxPrice));
            }
            if (filterStock) {
                predicates.add(cb.greaterThan(variantJoin.get("quantityInStock"), 0));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}