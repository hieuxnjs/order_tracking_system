package com.hieu.order_tracking_system.entity;

import com.hieu.order_tracking_system.enums.CarrierCode;
import com.hieu.order_tracking_system.enums.OrderStatus;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class Order extends BaseEntity {

    @Column(name = "order_code", length = 50, nullable = false, unique = true)
    private String orderCode;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "discount_coupon_id")
    private Coupon discountCoupon;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "freeship_coupon_id")
    private Coupon freeshipCoupon;

    @Enumerated(EnumType.STRING)
    @Column(name = "carrier_code", length = 50)
    private CarrierCode carrierCode;

    @Column(name = "tracking_number", length = 100, unique = true)
    private String trackingNumber;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "order_status", length = 50, nullable = false)
    private OrderStatus orderStatus = OrderStatus.PENDING;

    @Column(name = "subtotal", precision = 15, scale = 2, nullable = false)
    private BigDecimal subtotal;

    @Builder.Default
    @Column(name = "discount_amount", precision = 15, scale = 2, nullable = false)
    private BigDecimal discountAmount = BigDecimal.ZERO;

    @Builder.Default
    @Column(name = "shipping_fee", precision = 15, scale = 2, nullable = false)
    private BigDecimal shippingFee = BigDecimal.ZERO;

    @Builder.Default
    @Column(name = "shipping_discount_amount", precision = 15, scale = 2, nullable = false)
    private BigDecimal shippingDiscountAmount = BigDecimal.ZERO;

    @Column(name = "grand_total", precision = 15, scale = 2, nullable = false)
    private BigDecimal grandTotal;

    @Column(name = "recipient_name", nullable = false)
    private String recipientName;

    @Column(name = "recipient_phone", length = 20, nullable = false)
    private String recipientPhone;

    @Column(name = "shipping_province_city", length = 100, nullable = false)
    private String shippingProvinceCity;

    @Column(name = "shipping_ward_commune", length = 100, nullable = false)
    private String shippingWardCommune;

    @Column(name = "shipping_detail", nullable = false)
    private String shippingDetail;

    @Column(name = "note", columnDefinition = "TEXT")
    private String note;

    @Column(name = "estimated_delivery_date")
    private LocalDate estimatedDeliveryDate;

    @Column(name = "payment_expired_at")
    private LocalDateTime paymentExpiredAt;

    @Builder.Default
    @OneToMany(mappedBy = "order", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();

    public void addItem(OrderItem item) {
        items.add(item);
        item.setOrder(this);
    }
}

