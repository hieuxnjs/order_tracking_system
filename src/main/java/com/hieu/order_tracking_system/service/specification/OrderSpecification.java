package com.hieu.order_tracking_system.service.specification;

import com.hieu.order_tracking_system.entity.Order;
import com.hieu.order_tracking_system.enums.CarrierCode;
import com.hieu.order_tracking_system.enums.OrderStatus;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

public final class OrderSpecification {

    private OrderSpecification() {
    }

    public static Specification<Order> filter(
            String keyword,
            OrderStatus status,
            CarrierCode carrierCode,
            LocalDateTime fromDate,
            LocalDateTime toDate
    ) {
        return Specification.allOf(
                notDeleted(),
                fetchUser(),
                hasKeyword(keyword),
                hasStatus(status),
                hasCarrier(carrierCode),
                createdFrom(fromDate),
                createdTo(toDate)
        );
    }

    private static Specification<Order> notDeleted() {
        return (root, query, cb) -> cb.isFalse(root.get("deleted"));
    }

    private static Specification<Order> fetchUser() {
        return (root, query, cb) -> {
            if (query != null && query.getResultType() != Long.class && query.getResultType() != long.class) {
                root.fetch("user", JoinType.LEFT);
            }
            return cb.conjunction();
        };
    }

    private static Specification<Order> hasKeyword(String keyword) {
        if (!StringUtils.hasText(keyword)) {
            return Specification.unrestricted();
        }
        String pattern = "%" + keyword.trim().toLowerCase() + "%";
        return (root, query, cb) -> cb.or(
                cb.like(cb.lower(root.get("orderCode")), pattern),
                cb.like(cb.lower(root.get("trackingNumber")), pattern),
                cb.like(cb.lower(root.get("recipientName")), pattern),
                cb.like(cb.lower(root.get("recipientPhone")), pattern)
        );
    }

    private static Specification<Order> hasStatus(OrderStatus status) {
        if (status == null) {
            return Specification.unrestricted();
        }
        return (root, query, cb) -> cb.equal(root.get("orderStatus"), status);
    }

    private static Specification<Order> hasCarrier(CarrierCode carrierCode) {
        if (carrierCode == null) {
            return Specification.unrestricted();
        }
        return (root, query, cb) -> cb.equal(root.get("carrierCode"), carrierCode);
    }

    private static Specification<Order> createdFrom(LocalDateTime fromDate) {
        if (fromDate == null) {
            return Specification.unrestricted();
        }
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("createdAt"), fromDate);
    }

    private static Specification<Order> createdTo(LocalDateTime toDate) {
        if (toDate == null) {
            return Specification.unrestricted();
        }
        return (root, query, cb) -> cb.lessThanOrEqualTo(root.get("createdAt"), toDate);
    }
}