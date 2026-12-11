package com.hieu.order_tracking_system.service.specification;

import com.hieu.order_tracking_system.entity.Order;
import com.hieu.order_tracking_system.entity.Payment;
import com.hieu.order_tracking_system.enums.PaymentMethod;
import com.hieu.order_tracking_system.enums.PaymentProvider;
import com.hieu.order_tracking_system.enums.PaymentStatus;
import jakarta.persistence.criteria.Fetch;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

public final class PaymentSpecification {

    private PaymentSpecification() {
    }

    public static Specification<Payment> filter(
            String keyword,
            PaymentMethod paymentMethod,
            PaymentProvider paymentProvider,
            PaymentStatus paymentStatus,
            LocalDateTime fromDate,
            LocalDateTime toDate
    ) {
        return Specification.allOf(
                notDeleted(),
                fetchOrderAndUser(),
                hasKeyword(keyword),
                hasMethod(paymentMethod),
                hasProvider(paymentProvider),
                hasStatus(paymentStatus),
                createdFrom(fromDate),
                createdTo(toDate)
        );
    }

    private static Specification<Payment> notDeleted() {
        return (root, query, cb) -> cb.isFalse(root.get("deleted"));
    }

    private static Specification<Payment> fetchOrderAndUser() {
        return (root, query, cb) -> {
            if (query != null && query.getResultType() != Long.class && query.getResultType() != long.class) {
                Fetch<Payment, Order> orderFetch = root.fetch("order", JoinType.INNER);
                orderFetch.fetch("user", JoinType.INNER);
            }
            return cb.conjunction();
        };
    }

    private static Specification<Payment> hasKeyword(String keyword) {
        if (!StringUtils.hasText(keyword)) {
            return Specification.unrestricted();
        }
        String pattern = "%" + keyword.trim().toLowerCase() + "%";
        return (root, query, cb) -> {
            Join<Payment, Order> orderJoin = root.join("order", JoinType.INNER);
            return cb.or(
                    cb.like(cb.lower(root.get("providerTransactionId")), pattern),
                    cb.like(cb.lower(orderJoin.get("orderCode")), pattern),
                    cb.like(cb.lower(orderJoin.get("recipientPhone")), pattern)
            );
        };
    }

    private static Specification<Payment> hasMethod(PaymentMethod method) {
        if (method == null) {
            return Specification.unrestricted();
        }
        return (root, query, cb) -> cb.equal(root.get("paymentMethod"), method);
    }

    private static Specification<Payment> hasProvider(PaymentProvider provider) {
        if (provider == null) {
            return Specification.unrestricted();
        }
        return (root, query, cb) -> cb.equal(root.get("paymentProvider"), provider);
    }

    private static Specification<Payment> hasStatus(PaymentStatus status) {
        if (status == null) {
            return Specification.unrestricted();
        }
        return (root, query, cb) -> cb.equal(root.get("paymentStatus"), status);
    }

    private static Specification<Payment> createdFrom(LocalDateTime fromDate) {
        if (fromDate == null) {
            return Specification.unrestricted();
        }
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("createdAt"), fromDate);
    }

    private static Specification<Payment> createdTo(LocalDateTime toDate) {
        if (toDate == null) {
            return Specification.unrestricted();
        }
        return (root, query, cb) -> cb.lessThanOrEqualTo(root.get("createdAt"), toDate);
    }
}