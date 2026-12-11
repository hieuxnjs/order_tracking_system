package com.hieu.order_tracking_system.service.impl;

import com.hieu.order_tracking_system.dto.request.*;
import com.hieu.order_tracking_system.dto.response.OrderDetailResponse;
import com.hieu.order_tracking_system.dto.response.OrderSummaryResponse;
import com.hieu.order_tracking_system.dto.response.PageResponse;
import com.hieu.order_tracking_system.entity.*;
import com.hieu.order_tracking_system.enums.*;
import com.hieu.order_tracking_system.exception.ApplicationException;
import com.hieu.order_tracking_system.exception.ErrorCode;
import com.hieu.order_tracking_system.mapper.OrderMapper;
import com.hieu.order_tracking_system.repository.*;
import com.hieu.order_tracking_system.security.SecurityUtils;
import com.hieu.order_tracking_system.service.CouponService;
import com.hieu.order_tracking_system.service.OrderService;
import com.hieu.order_tracking_system.service.specification.OrderSpecification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private static final int ONLINE_PAYMENT_TIMEOUT_MINUTES = 15;
    private static final String ALPHANUMERIC = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyyMMdd");

    private static final Set<OrderStatus> SHIPPER_ALLOWED_TARGETS = EnumSet.of(
            OrderStatus.SHIPPING,
            OrderStatus.DELIVERED,
            OrderStatus.FAILED,
            OrderStatus.REATTEMPT,
            OrderStatus.RETURNING
    );

    private static final Set<OrderStatus> EMAIL_TRIGGER_STATUSES = EnumSet.of(
            OrderStatus.PENDING,
            OrderStatus.CONFIRMED,
            OrderStatus.SHIPPING,
            OrderStatus.DELIVERED,
            OrderStatus.FAILED,
            OrderStatus.CANCELLED,
            OrderStatus.RETURNED
    );

    private final OrderRepository orderRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductVariantRepository productVariantRepository;
    private final AddressRepository addressRepository;
    private final UserRepository userRepository;
    private final PaymentRepository paymentRepository;
    private final TrackingLogRepository trackingLogRepository;
    private final NotificationRepository notificationRepository;
    private final CouponService couponService;
    private final OrderMapper orderMapper;

    @Override
    @Transactional
    public OrderDetailResponse createOrder(CreateOrderRequest request) {
        String userId = SecurityUtils.getCurrentUserId();
        User currentUser = userRepository.findByIdAndDeletedFalse(userId)
                .orElseThrow(() -> new ApplicationException(ErrorCode.RESOURCE_NOT_FOUND, "Tài khoản không tồn tại"));

        // 1. Validate phương thức thanh toán
        if (request.getPaymentMethod() == PaymentMethod.ONLINE && request.getPaymentProvider() == null) {
            throw new ApplicationException(
                    ErrorCode.VALIDATION_FAILED,
                    "Vui lòng chọn cổng thanh toán (VNPAY, MOMO, STRIPE) khi thanh toán trực tuyến"
            );
        }

        // 2. Xác thực địa chỉ nhận hàng thuộc về user hiện tại
        Address address = addressRepository.findByIdAndUserIdAndDeletedFalse(request.getAddressId(), userId)
                .orElseThrow(() -> new ApplicationException(ErrorCode.RESOURCE_NOT_FOUND, "Địa chỉ giao hàng không tồn tại"));

        // 3. Lấy đúng các cartItem được khách tick chọn
        Set<String> uniqueCartItemIds = new LinkedHashSet<>(request.getCartItemIds());
        List<CartItem> selectedCartItems = cartItemRepository
                .findActiveItemsByIdsAndUserIdWithProduct(uniqueCartItemIds, userId);

        if (selectedCartItems.isEmpty() || selectedCartItems.size() != uniqueCartItemIds.size()) {
            throw new ApplicationException(
                    ErrorCode.CART_EMPTY,
                    "Một hoặc nhiều sản phẩm đã chọn không còn trong giỏ hàng"
            );
        }

        // 4. PESSIMISTIC LOCK tồn kho theo danh sách variantId đã sắp xếp (chống Overselling & Deadlock)
        List<String> variantIds = selectedCartItems.stream()
                .map(ci -> ci.getProductVariant().getId())
                .distinct()
                .sorted()
                .toList();

        Map<String, ProductVariant> lockedVariantMap = productVariantRepository
                .findAllActiveByIdInForUpdate(variantIds)
                .stream()
                .collect(Collectors.toMap(ProductVariant::getId, Function.identity()));

        if (lockedVariantMap.size() != variantIds.size()) {
            throw new ApplicationException(
                    ErrorCode.RESOURCE_NOT_FOUND,
                    "Một số sản phẩm trong giỏ đã ngừng kinh doanh"
            );
        }

        // 5. Kiểm tra tồn kho, trừ kho và dựng danh sách OrderItem (Snapshot)
        BigDecimal subtotal = BigDecimal.ZERO;
        int totalWeightGram = 0;
        List<OrderItem> orderItems = new ArrayList<>();

        for (CartItem cartItem : selectedCartItems) {
            ProductVariant variant = lockedVariantMap.get(cartItem.getProductVariant().getId());
            int qty = cartItem.getQuantity();

            if (qty > variant.getQuantityInStock()) {
                throw new ApplicationException(
                        ErrorCode.OUT_OF_STOCK,
                        String.format(
                                "Sản phẩm '%s - %s' chỉ còn %d sản phẩm trong kho",
                                variant.getProduct().getName(),
                                variant.getVariantName(),
                                variant.getQuantityInStock()
                        )
                );
            }

            // Trừ tồn kho dưới Pessimistic Lock
            variant.setQuantityInStock(variant.getQuantityInStock() - qty);

            BigDecimal lineSubtotal = variant.getPrice().multiply(BigDecimal.valueOf(qty));
            subtotal = subtotal.add(lineSubtotal);
            totalWeightGram += (variant.getWeightGram() != null ? variant.getWeightGram() : 0) * qty;

            String snapshotImage = StringUtils.hasText(variant.getImageUrl())
                    ? variant.getImageUrl()
                    : variant.getProduct().getImageUrl();

            OrderItem orderItem = OrderItem.builder()
                    .productVariant(variant)
                    .productName(variant.getProduct().getName())
                    .variantName(variant.getVariantName())
                    .sku(variant.getSku())
                    .imageUrl(snapshotImage)
                    .quantity(qty)
                    .unitPrice(variant.getPrice())
                    .subtotal(lineSubtotal)
                    .build();
            orderItems.add(orderItem);
        }
        productVariantRepository.saveAll(lockedVariantMap.values());

        // 6. Tự động gán đơn vị vận chuyển (rẻ nhất nếu khách không chọn) & tính phí ship
        final int finalWeight = totalWeightGram;
        CarrierCode carrier = request.getCarrierCode() != null
                ? request.getCarrierCode()
                : Arrays.stream(CarrierCode.values())
                .min(Comparator.comparing(c -> c.calculateShippingFee(finalWeight)))
                .orElse(CarrierCode.GHTK);

        BigDecimal shippingFee = carrier.calculateShippingFee(finalWeight);
        LocalDate estimatedDeliveryDate = LocalDate.now().plusDays(carrier.getEstimatedDays());

        // 7. Áp dụng Coupon với OPTIMISTIC LOCK + SPRING RETRY (kèm bù trừ nếu có lỗi phát sinh)
        List<String> consumedCouponIds = new ArrayList<>();
        try {
            Coupon discountCoupon = null;
            BigDecimal discountAmount = BigDecimal.ZERO;
            if (StringUtils.hasText(request.getDiscountCouponCode())) {
                discountCoupon = couponService.consumeCouponWithRetry(
                        request.getDiscountCouponCode(), CouponCategory.DISCOUNT, subtotal
                );
                consumedCouponIds.add(discountCoupon.getId());
                discountAmount = couponService.calculateDiscountAmount(discountCoupon, subtotal);
            }

            Coupon freeshipCoupon = null;
            BigDecimal shippingDiscountAmount = BigDecimal.ZERO;
            if (StringUtils.hasText(request.getFreeshipCouponCode())) {
                freeshipCoupon = couponService.consumeCouponWithRetry(
                        request.getFreeshipCouponCode(), CouponCategory.FREESHIP, subtotal
                );
                consumedCouponIds.add(freeshipCoupon.getId());
                shippingDiscountAmount = couponService.calculateDiscountAmount(freeshipCoupon, shippingFee);
            }

            // 8. Tính tổng thanh toán cuối cùng bằng BigDecimal
            BigDecimal netShippingFee = shippingFee.subtract(shippingDiscountAmount).max(BigDecimal.ZERO);
            BigDecimal grandTotal = subtotal.subtract(discountAmount).add(netShippingFee).max(BigDecimal.ZERO);

            boolean isOnline = request.getPaymentMethod() == PaymentMethod.ONLINE;
            OrderStatus initialStatus = isOnline ? OrderStatus.AWAITING_PAYMENT : OrderStatus.PENDING;

            // 9. Tạo đơn hàng với Snapshot địa chỉ + mã đơn + mã vận đơn duy nhất
            Order order = Order.builder()
                    .orderCode(generateOrderCode())
                    .user(currentUser)
                    .discountCoupon(discountCoupon)
                    .freeshipCoupon(freeshipCoupon)
                    .carrierCode(carrier)
                    .trackingNumber(generateTrackingNumber(carrier))
                    .orderStatus(initialStatus)
                    .subtotal(subtotal)
                    .discountAmount(discountAmount)
                    .shippingFee(shippingFee)
                    .shippingDiscountAmount(shippingDiscountAmount)
                    .grandTotal(grandTotal)
                    .recipientName(address.getRecipientName())
                    .recipientPhone(address.getRecipientPhone())
                    .shippingProvinceCity(address.getProvinceCity())
                    .shippingWardCommune(address.getWardCommune())
                    .shippingDetail(address.getDetail())
                    .note(request.getNote())
                    .estimatedDeliveryDate(estimatedDeliveryDate)
                    .paymentExpiredAt(isOnline ? LocalDateTime.now().plusMinutes(ONLINE_PAYMENT_TIMEOUT_MINUTES) : null)
                    .build();

            orderItems.forEach(order::addItem);
            Order savedOrder = orderRepository.save(order);

            // 10. Tạo bản ghi Payment
            Payment payment = Payment.builder()
                    .order(savedOrder)
                    .paymentMethod(request.getPaymentMethod())
                    .paymentProvider(isOnline ? request.getPaymentProvider() : null)
                    .amount(grandTotal)
                    .paymentStatus(isOnline ? PaymentStatus.PENDING : PaymentStatus.UNPAID)
                    .build();
            Payment savedPayment = paymentRepository.save(payment);

            // 11. Ghi TrackingLog khởi tạo
            String initDescription = isOnline
                    ? "Đơn hàng đã được tạo, đang chờ thanh toán trực tuyến qua " + request.getPaymentProvider()
                    : "Đơn hàng COD đã được tiếp nhận và đang chờ xác nhận";
            TrackingLog initialLog = recordTrackingLog(savedOrder, currentUser, null, initialStatus, "Hệ thống", initDescription);

            // 12. Đẩy thông báo Email bất đồng bộ cho đơn COD (đơn ONLINE chờ webhook thành công)
            if (!isOnline) {
                enqueueOrderNotification(savedOrder, initialStatus, initDescription);
            }

            // 13. Chỉ xóa mềm đúng các sản phẩm đã đặt mua trong giỏ hàng
            String cartId = selectedCartItems.getFirst().getCart().getId();
            cartItemRepository.softDeleteByIdsAndCartId(
                    uniqueCartItemIds, cartId, LocalDateTime.now(), currentUser.getEmail()
            );

            return orderMapper.toDetailResponse(savedOrder, savedPayment, List.of(initialLog));
        } catch (RuntimeException ex) {
            // Hoàn lại lượt dùng coupon đã commit ở transaction REQUIRES_NEW nếu luồng chính rollback
            consumedCouponIds.forEach(couponService::releaseCouponUsageWithRetry);
            throw ex;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<OrderSummaryResponse> getMyOrders(OrderStatus status, Pageable pageable) {
        String userId = SecurityUtils.getCurrentUserId();
        Page<Order> page = (status != null)
                ? orderRepository.findAllByUserIdAndOrderStatusAndDeletedFalse(userId, status, pageable)
                : orderRepository.findAllByUserIdAndDeletedFalse(userId, pageable);
        return PageResponse.from(page.map(orderMapper::toSummaryResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<OrderSummaryResponse> searchOrders(
            String keyword,
            OrderStatus status,
            CarrierCode carrierCode,
            LocalDateTime fromDate,
            LocalDateTime toDate,
            Pageable pageable
    ) {
        Specification<Order> spec = OrderSpecification.filter(keyword, status, carrierCode, fromDate, toDate);
        Page<Order> page = orderRepository.findAll(spec, pageable);
        return PageResponse.from(page.map(orderMapper::toSummaryResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public OrderDetailResponse getOrderDetail(String orderId) {
        Order order = orderRepository.findActiveByIdWithDetails(orderId)
                .orElseThrow(() -> new ApplicationException(ErrorCode.RESOURCE_NOT_FOUND, "Không tìm thấy đơn hàng"));

        enforceOrderReadPermission(order);
        return assembleOrderDetail(order);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderDetailResponse trackOrderByTrackingNumber(String trackingNumber) {
        Order order = orderRepository.findActiveByTrackingNumberWithDetails(trackingNumber.trim())
                .orElseThrow(() -> new ApplicationException(
                        ErrorCode.RESOURCE_NOT_FOUND,
                        "Không tìm thấy vận đơn với mã: " + trackingNumber
                ));

        enforceOrderReadPermission(order);
        return assembleOrderDetail(order);
    }

    @Override
    @Transactional
    public OrderDetailResponse updateOrderStatus(String orderId, UpdateOrderStatusRequest request) {
        Order order = orderRepository.findActiveByIdWithDetails(orderId)
                .orElseThrow(() -> new ApplicationException(ErrorCode.RESOURCE_NOT_FOUND, "Không tìm thấy đơn hàng"));

        OrderStatus oldStatus = order.getOrderStatus();
        OrderStatus newStatus = request.getNewStatus();

        // 1. Kiểm tra State Machine chặt chẽ
        if (!oldStatus.canTransitionTo(newStatus)) {
            throw new ApplicationException(
                    ErrorCode.INVALID_ORDER_TRANSITION,
                    String.format("Không thể chuyển trạng thái đơn hàng từ %s sang %s", oldStatus, newStatus)
            );
        }

        // 2. Kiểm tra phân quyền vai trò cho bước chuyển trạng thái
        Role currentRole = SecurityUtils.getCurrentUserRole();
        if (currentRole == Role.SHIPPER && !SHIPPER_ALLOWED_TARGETS.contains(newStatus)) {
            throw new ApplicationException(
                    ErrorCode.ACCESS_DENIED,
                    "Shipper không có quyền chuyển đơn hàng sang trạng thái " + newStatus
            );
        }

        User actor = userRepository.findByIdAndDeletedFalse(SecurityUtils.getCurrentUserId()).orElse(null);

        // 3. Cập nhật trạng thái đơn hàng
        order.setOrderStatus(newStatus);
        orderRepository.save(order);

        // 4. Xử lý nghiệp vụ đi kèm theo trạng thái đích
        if (newStatus == OrderStatus.DELIVERED) {
            markCodPaymentAsPaid(order.getId());
        } else if (newStatus == OrderStatus.CANCELLED || newStatus == OrderStatus.RETURNED) {
            restoreInventoryWithPessimisticLock(order);
            if (newStatus == OrderStatus.CANCELLED) {
                releaseOrderCoupons(order);
            }
        }

        // 5. Ghi vết TrackingLog trong cùng Transaction
        String description = StringUtils.hasText(request.getDescription())
                ? request.getDescription().trim()
                : buildDefaultStatusDescription(newStatus);
        recordTrackingLog(order, actor, oldStatus, newStatus, request.getLocation(), description);

        // 6. Đẩy thông báo Email bất đồng bộ vào hàng đợi notifications
        if (EMAIL_TRIGGER_STATUSES.contains(newStatus)) {
            enqueueOrderNotification(order, newStatus, description);
        }

        return assembleOrderDetail(order);
    }

    @Override
    @Transactional
    public OrderDetailResponse cancelMyOrder(String orderId, CancelOrderRequest request) {
        Order order = orderRepository.findActiveByIdWithDetails(orderId)
                .orElseThrow(() -> new ApplicationException(ErrorCode.RESOURCE_NOT_FOUND, "Không tìm thấy đơn hàng"));

        String currentUserId = SecurityUtils.getCurrentUserId();
        Role currentRole = SecurityUtils.getCurrentUserRole();
        if (currentRole == Role.USER && !order.getUser().getId().equals(currentUserId)) {
            throw new ApplicationException(ErrorCode.ACCESS_DENIED, "Bạn không có quyền hủy đơn hàng của người khác");
        }

        OrderStatus oldStatus = order.getOrderStatus();
        if (oldStatus != OrderStatus.AWAITING_PAYMENT && oldStatus != OrderStatus.PENDING) {
            throw new ApplicationException(
                    ErrorCode.INVALID_ORDER_TRANSITION,
                    "Chỉ có thể hủy đơn hàng khi đang chờ thanh toán hoặc chờ xác nhận (trạng thái hiện tại: " + oldStatus + ")"
            );
        }

        User actor = userRepository.findByIdAndDeletedFalse(currentUserId).orElse(null);

        order.setOrderStatus(OrderStatus.CANCELLED);
        orderRepository.save(order);

        // Hoàn tồn kho & hoàn lượt coupon
        restoreInventoryWithPessimisticLock(order);
        releaseOrderCoupons(order);

        // Nếu đang chờ thanh toán Online thì đánh dấu giao dịch FAILED
        paymentRepository.findFirstByOrderIdAndDeletedFalseOrderByCreatedAtDesc(order.getId())
                .ifPresent(payment -> {
                    if (payment.getPaymentStatus() == PaymentStatus.PENDING) {
                        payment.setPaymentStatus(PaymentStatus.FAILED);
                        paymentRepository.save(payment);
                    }
                });

        String reason = (request != null && StringUtils.hasText(request.getReason()))
                ? "Khách hàng hủy đơn: " + request.getReason().trim()
                : "Khách hàng yêu cầu hủy đơn hàng";

        recordTrackingLog(order, actor, oldStatus, OrderStatus.CANCELLED, "Khách hàng", reason);
        enqueueOrderNotification(order, OrderStatus.CANCELLED, reason);

        return assembleOrderDetail(order);
    }

    @Override
    @Transactional
    public OrderDetailResponse handlePaymentWebhook(PaymentWebhookRequest request) {
        Order order = orderRepository.findActiveByOrderCodeWithDetails(request.getOrderCode().trim())
                .orElseThrow(() -> new ApplicationException(ErrorCode.RESOURCE_NOT_FOUND, "Không tìm thấy đơn hàng"));

        Payment payment = paymentRepository.findFirstByOrderIdAndDeletedFalseOrderByCreatedAtDesc(order.getId())
                .orElseThrow(() -> new ApplicationException(ErrorCode.RESOURCE_NOT_FOUND, "Không tìm thấy bản ghi thanh toán"));

        // Chống xử lý trùng webhook (Idempotency)
        if (payment.getPaymentStatus() == PaymentStatus.PAID) {
            log.info("Webhook already processed for orderCode={}", order.getOrderCode());
            return assembleOrderDetail(order);
        }

        if (order.getOrderStatus() != OrderStatus.AWAITING_PAYMENT) {
            throw new ApplicationException(
                    ErrorCode.INVALID_ORDER_TRANSITION,
                    "Đơn hàng không ở trạng thái chờ thanh toán (trạng thái hiện tại: " + order.getOrderStatus() + ")"
            );
        }

        if (paymentRepository.existsByProviderTransactionId(request.getProviderTransactionId())) {
            throw new ApplicationException(ErrorCode.DATA_INTEGRITY_VIOLATION, "Mã giao dịch thanh toán đã được ghi nhận trước đó");
        }

        payment.setProviderTransactionId(request.getProviderTransactionId());
        payment.setPaymentProvider(request.getPaymentProvider());
        payment.setRawWebhookPayload(request.getRawPayload());

        if (Boolean.TRUE.equals(request.getSuccess())) {
            payment.setPaymentStatus(PaymentStatus.PAID);
            payment.setPaidAt(LocalDateTime.now());
            paymentRepository.save(payment);

            OrderStatus oldStatus = order.getOrderStatus();
            order.setOrderStatus(OrderStatus.PENDING);
            order.setPaymentExpiredAt(null);
            orderRepository.save(order);

            String desc = "Thanh toán trực tuyến thành công qua " + request.getPaymentProvider()
                    + " (Mã GD: " + request.getProviderTransactionId() + "). Đơn hàng đã chuyển sang chờ xác nhận.";
            recordTrackingLog(order, null, oldStatus, OrderStatus.PENDING, "Cổng thanh toán", desc);
            enqueueOrderNotification(order, OrderStatus.PENDING, desc);
        } else {
            payment.setPaymentStatus(PaymentStatus.FAILED);
            paymentRepository.save(payment);

            OrderStatus oldStatus = order.getOrderStatus();
            order.setOrderStatus(OrderStatus.CANCELLED);
            orderRepository.save(order);

            restoreInventoryWithPessimisticLock(order);
            releaseOrderCoupons(order);

            String desc = "Thanh toán trực tuyến thất bại. Đơn hàng đã tự động hủy và hoàn kho.";
            recordTrackingLog(order, null, oldStatus, OrderStatus.CANCELLED, "Cổng thanh toán", desc);
            enqueueOrderNotification(order, OrderStatus.CANCELLED, desc);
        }

        return assembleOrderDetail(order);
    }

    // =========================================================================
    // HELPER METHODS
    // =========================================================================

    private void enforceOrderReadPermission(Order order) {
        if (SecurityUtils.getCurrentUserRole() == Role.USER
                && !order.getUser().getId().equals(SecurityUtils.getCurrentUserId())) {
            throw new ApplicationException(ErrorCode.ACCESS_DENIED, "Bạn không có quyền xem đơn hàng này");
        }
    }

    private OrderDetailResponse assembleOrderDetail(Order order) {
        Payment payment = paymentRepository
                .findFirstByOrderIdAndDeletedFalseOrderByCreatedAtDesc(order.getId())
                .orElse(null);
        List<TrackingLog> logs = trackingLogRepository.findActiveByOrderIdWithActor(order.getId());
        return orderMapper.toDetailResponse(order, payment, logs);
    }

    private void markCodPaymentAsPaid(String orderId) {
        paymentRepository.findFirstByOrderIdAndDeletedFalseOrderByCreatedAtDesc(orderId)
                .ifPresent(payment -> {
                    if (payment.getPaymentMethod() == PaymentMethod.COD
                            && payment.getPaymentStatus() != PaymentStatus.PAID) {
                        payment.setPaymentStatus(PaymentStatus.PAID);
                        payment.setPaidAt(LocalDateTime.now());
                        paymentRepository.save(payment);
                    }
                });
    }

    private void restoreInventoryWithPessimisticLock(Order order) {
        Map<String, Integer> qtyByVariantId = order.getItems().stream()
                .filter(item -> item.getProductVariant() != null)
                .collect(Collectors.groupingBy(
                        item -> item.getProductVariant().getId(),
                        Collectors.summingInt(OrderItem::getQuantity)
                ));

        if (qtyByVariantId.isEmpty()) {
            return;
        }

        List<String> sortedIds = qtyByVariantId.keySet().stream().sorted().toList();
        List<ProductVariant> lockedVariants = productVariantRepository.findAllByIdInForUpdate(sortedIds);

        for (ProductVariant variant : lockedVariants) {
            int restoreQty = qtyByVariantId.getOrDefault(variant.getId(), 0);
            variant.setQuantityInStock(variant.getQuantityInStock() + restoreQty);
        }
        productVariantRepository.saveAll(lockedVariants);
    }

    private void releaseOrderCoupons(Order order) {
        if (order.getDiscountCoupon() != null) {
            couponService.releaseCouponUsageWithRetry(order.getDiscountCoupon().getId());
        }
        if (order.getFreeshipCoupon() != null) {
            couponService.releaseCouponUsageWithRetry(order.getFreeshipCoupon().getId());
        }
    }

    private TrackingLog recordTrackingLog(Order order,
                                          User actor,
                                          OrderStatus oldStatus,
                                          OrderStatus newStatus,
                                          String location,
                                          String description) {
        TrackingLog trackingLog = TrackingLog.builder()
                .order(order)
                .actor(actor)
                .oldStatus(oldStatus)
                .newStatus(newStatus)
                .location(location)
                .description(description)
                .build();
        return trackingLogRepository.save(trackingLog);
    }

    private void enqueueOrderNotification(Order order, OrderStatus status, String detailMessage) {
        String title = String.format("[Order Tracking] Cập nhật đơn hàng %s - %s", order.getOrderCode(), status.name());
        String content = String.format(
                "Xin chào %s,\n\nĐơn hàng %s (Mã vận đơn: %s) vừa chuyển sang trạng thái: %s.\nChi tiết: %s\nTổng thanh toán: %s VND\n\nCảm ơn bạn đã mua hàng!",
                order.getRecipientName(),
                order.getOrderCode(),
                order.getTrackingNumber(),
                status.name(),
                detailMessage,
                order.getGrandTotal()
        );

        Notification notification = Notification.builder()
                .order(order)
                .user(order.getUser())
                .recipient(order.getUser().getEmail())
                .notificationType(NotificationType.ORDER_STATUS)
                .title(title)
                .content(content)
                .notificationStatus(NotificationStatus.PENDING)
                .scheduledAt(LocalDateTime.now())
                .build();
        notificationRepository.save(notification);
    }

    private String buildDefaultStatusDescription(OrderStatus status) {
        return switch (status) {
            case CONFIRMED -> "Kho đã xác nhận đơn hàng";
            case PICKING -> "Nhân viên kho đang lấy hàng và đóng gói";
            case SHIPPING -> "Shipper đã lấy hàng và đang trên đường giao đến bạn";
            case DELIVERED -> "Đơn hàng đã được giao thành công";
            case FAILED -> "Giao hàng không thành công";
            case REATTEMPT -> "Đơn vị vận chuyển đang hẹn giao lại đơn hàng";
            case RETURNING -> "Đơn hàng đang được chuyển hoàn về kho";
            case RETURNED -> "Kho đã nhận lại hàng hoàn thành công";
            case CANCELLED -> "Đơn hàng đã bị hủy";
            default -> "Cập nhật trạng thái đơn hàng thành " + status.name();
        };
    }

    private String generateOrderCode() {
        return "ORD-" + LocalDate.now().format(DATE_FMT) + "-" + randomAlphaNum(6);
    }

    private String generateTrackingNumber(CarrierCode carrier) {
        return carrier.name() + "-" + LocalDate.now().format(DATE_FMT) + "-" + randomAlphaNum(8);
    }

    private String randomAlphaNum(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(ALPHANUMERIC.charAt(SECURE_RANDOM.nextInt(ALPHANUMERIC.length())));
        }
        return sb.toString();
    }
}