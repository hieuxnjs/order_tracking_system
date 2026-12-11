package com.hieu.order_tracking_system.service.impl;

import com.hieu.order_tracking_system.component.VnPayHelper;
import com.hieu.order_tracking_system.dto.request.InitiatePaymentRequest;
import com.hieu.order_tracking_system.dto.request.PaymentWebhookRequest;
import com.hieu.order_tracking_system.dto.request.RefundPaymentRequest;
import com.hieu.order_tracking_system.dto.response.OrderDetailResponse;
import com.hieu.order_tracking_system.dto.response.PageResponse;
import com.hieu.order_tracking_system.dto.response.PaymentDetailResponse;
import com.hieu.order_tracking_system.dto.response.PaymentInitiateResponse;
import com.hieu.order_tracking_system.entity.Notification;
import com.hieu.order_tracking_system.entity.Order;
import com.hieu.order_tracking_system.entity.Payment;
import com.hieu.order_tracking_system.enums.*;
import com.hieu.order_tracking_system.exception.ApplicationException;
import com.hieu.order_tracking_system.exception.ErrorCode;
import com.hieu.order_tracking_system.mapper.PaymentMapper;
import com.hieu.order_tracking_system.repository.NotificationRepository;
import com.hieu.order_tracking_system.repository.OrderRepository;
import com.hieu.order_tracking_system.repository.PaymentRepository;
import com.hieu.order_tracking_system.security.SecurityUtils;
import com.hieu.order_tracking_system.service.OrderService;
import com.hieu.order_tracking_system.service.PaymentService;
import com.hieu.order_tracking_system.service.specification.PaymentSpecification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final VnPayHelper vnPayHelper;

    private static final Set<OrderStatus> COD_CONFIRMABLE_ORDER_STATUSES = EnumSet.of(
            OrderStatus.SHIPPING,
            OrderStatus.DELIVERED
    );

    private static final Set<OrderStatus> REFUNDABLE_ORDER_STATUSES = EnumSet.of(
            OrderStatus.CANCELLED,
            OrderStatus.RETURNING,
            OrderStatus.RETURNED,
            OrderStatus.DELIVERED
    );

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final NotificationRepository notificationRepository;
    private final OrderService orderService;
    private final PaymentMapper paymentMapper;

    @Override
    @Transactional
    public PaymentInitiateResponse initiateOnlinePayment(String orderId, InitiatePaymentRequest request, String clientIp) {
        Order order = orderRepository.findActiveByIdWithDetails(orderId)
                .orElseThrow(() -> new ApplicationException(ErrorCode.RESOURCE_NOT_FOUND, "Không tìm thấy đơn hàng"));

        enforceOwnershipOrAdmin(order);

        if (order.getOrderStatus() != OrderStatus.AWAITING_PAYMENT) {
            throw new ApplicationException(
                    ErrorCode.INVALID_ORDER_TRANSITION,
                    "Chỉ có thể khởi tạo thanh toán cho đơn hàng ở trạng thái AWAITING_PAYMENT (hiện tại: " + order.getOrderStatus() + ")"
            );
        }

        if (order.getPaymentExpiredAt() != null && order.getPaymentExpiredAt().isBefore(LocalDateTime.now())) {
            throw new ApplicationException(
                    ErrorCode.INVALID_ORDER_TRANSITION,
                    "Đơn hàng đã quá thời hạn thanh toán trực tuyến"
            );
        }

        Payment payment = paymentRepository.findFirstByOrderIdAndDeletedFalseOrderByCreatedAtDesc(orderId)
                .orElseThrow(() -> new ApplicationException(ErrorCode.RESOURCE_NOT_FOUND, "Không tìm thấy bản ghi thanh toán"));

        if (payment.getPaymentMethod() != PaymentMethod.ONLINE) {
            throw new ApplicationException(
                    ErrorCode.VALIDATION_FAILED,
                    "Đơn hàng này sử dụng phương thức COD, không hỗ trợ khởi tạo cổng thanh toán trực tuyến"
            );
        }

        if (payment.getPaymentStatus() == PaymentStatus.PAID) {
            throw new ApplicationException(ErrorCode.DATA_INTEGRITY_VIOLATION, "Đơn hàng này đã được thanh toán trước đó");
        }

        // Cho phép khách đổi cổng thanh toán nếu có gửi lên
        if (request != null && request.getPaymentProvider() != null) {
            payment.setPaymentProvider(request.getPaymentProvider());
        }
        if (payment.getPaymentProvider() == null) {
            throw new ApplicationException(ErrorCode.VALIDATION_FAILED, "Vui lòng chọn cổng thanh toán (VNPAY, MOMO, STRIPE)");
        }

        payment.setPaymentStatus(PaymentStatus.PENDING);
        paymentRepository.save(payment);

        String paymentUrl = (payment.getPaymentProvider() == PaymentProvider.VNPAY)
                ? vnPayHelper.createPaymentUrl(order, clientIp)
                : buildMockGatewayUrl(payment.getPaymentProvider(), order);

        return PaymentInitiateResponse.builder()
                .paymentId(payment.getId())
                .orderId(order.getId())
                .orderCode(order.getOrderCode())
                .paymentProvider(payment.getPaymentProvider())
                .amount(payment.getAmount())
                .paymentUrl(paymentUrl) // <-- Sửa từ mockPaymentUrl thành paymentUrl
                .expiredAt(order.getPaymentExpiredAt())
                .build();
    }

    @Override
    @Transactional
    public OrderDetailResponse handleVnPayReturn(Map<String, String> params) {
        if (!vnPayHelper.verifySignature(params)) {
            throw new ApplicationException(ErrorCode.VALIDATION_FAILED, "Chữ ký xác thực từ VNPAY không hợp lệ");
        }

        String orderCode = params.get("vnp_TxnRef");
        String responseCode = params.get("vnp_ResponseCode");
        String transactionStatus = params.get("vnp_TransactionStatus");
        String transactionNo = params.getOrDefault("vnp_TransactionNo", "VNP-" + System.currentTimeMillis());

        boolean isSuccess = "00".equals(responseCode) && "00".equals(transactionStatus);

        PaymentWebhookRequest webhookRequest = new PaymentWebhookRequest();
        webhookRequest.setOrderCode(orderCode);
        webhookRequest.setProviderTransactionId(transactionNo);
        webhookRequest.setPaymentProvider(PaymentProvider.VNPAY);
        webhookRequest.setSuccess(isSuccess);
        webhookRequest.setRawPayload(params.toString());

        return orderService.handlePaymentWebhook(webhookRequest);
    }

    @Override
    @Transactional
    public OrderDetailResponse handlePaymentWebhook(PaymentWebhookRequest request) {
        return orderService.handlePaymentWebhook(request);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentDetailResponse> getPaymentsByOrderId(String orderId) {
        Order order = orderRepository.findActiveByIdWithDetails(orderId)
                .orElseThrow(() -> new ApplicationException(ErrorCode.RESOURCE_NOT_FOUND, "Không tìm thấy đơn hàng"));

        enforceReadPermission(order);

        return paymentRepository.findActiveByOrderIdWithOrder(orderId).stream()
                .map(paymentMapper::toDetailResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentDetailResponse getPaymentById(String paymentId) {
        Payment payment = paymentRepository.findActiveByIdWithOrder(paymentId)
                .orElseThrow(() -> new ApplicationException(ErrorCode.RESOURCE_NOT_FOUND, "Không tìm thấy giao dịch thanh toán"));

        enforceReadPermission(payment.getOrder());
        return paymentMapper.toDetailResponse(payment);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<PaymentDetailResponse> searchPayments(
            String keyword,
            PaymentMethod paymentMethod,
            PaymentProvider paymentProvider,
            PaymentStatus paymentStatus,
            LocalDateTime fromDate,
            LocalDateTime toDate,
            Pageable pageable
    ) {
        Specification<Payment> spec = PaymentSpecification.filter(
                keyword, paymentMethod, paymentProvider, paymentStatus, fromDate, toDate
        );
        Page<Payment> page = paymentRepository.findAll(spec, pageable);
        return PageResponse.from(page.map(paymentMapper::toDetailResponse));
    }

    @Override
    @Transactional
    public PaymentDetailResponse confirmCodPayment(String paymentId) {
        Payment payment = paymentRepository.findActiveByIdWithOrder(paymentId)
                .orElseThrow(() -> new ApplicationException(ErrorCode.RESOURCE_NOT_FOUND, "Không tìm thấy giao dịch thanh toán"));

        if (payment.getPaymentMethod() != PaymentMethod.COD) {
            throw new ApplicationException(
                    ErrorCode.VALIDATION_FAILED,
                    "Chỉ áp dụng xác nhận thu hộ cho đơn hàng thanh toán COD"
            );
        }

        if (payment.getPaymentStatus() == PaymentStatus.PAID) {
            throw new ApplicationException(ErrorCode.DATA_INTEGRITY_VIOLATION, "Giao dịch COD này đã được xác nhận thu tiền");
        }

        Order order = payment.getOrder();
        if (!COD_CONFIRMABLE_ORDER_STATUSES.contains(order.getOrderStatus())) {
            throw new ApplicationException(
                    ErrorCode.INVALID_ORDER_TRANSITION,
                    "Chỉ có thể xác nhận thu tiền COD khi đơn đang giao (SHIPPING) hoặc đã giao (DELIVERED)"
            );
        }

        payment.setPaymentStatus(PaymentStatus.PAID);
        payment.setPaidAt(LocalDateTime.now());
        Payment saved = paymentRepository.save(payment);

        log.info("Confirmed COD payment id={} for orderCode={} by {}",
                saved.getId(), order.getOrderCode(), SecurityUtils.getCurrentUserEmail());
        return paymentMapper.toDetailResponse(saved);
    }

    @Override
    @Transactional
    public PaymentDetailResponse refundPayment(String paymentId, RefundPaymentRequest request) {
        Payment payment = paymentRepository.findActiveByIdWithOrder(paymentId)
                .orElseThrow(() -> new ApplicationException(ErrorCode.RESOURCE_NOT_FOUND, "Không tìm thấy giao dịch thanh toán"));

        if (payment.getPaymentStatus() != PaymentStatus.PAID) {
            throw new ApplicationException(
                    ErrorCode.VALIDATION_FAILED,
                    "Chỉ có thể hoàn tiền cho giao dịch đã thanh toán thành công (PAID)"
            );
        }

        Order order = payment.getOrder();
        if (!REFUNDABLE_ORDER_STATUSES.contains(order.getOrderStatus())) {
            throw new ApplicationException(
                    ErrorCode.INVALID_ORDER_TRANSITION,
                    "Đơn hàng ở trạng thái " + order.getOrderStatus() + " chưa đủ điều kiện hoàn tiền"
            );
        }

        payment.setPaymentStatus(PaymentStatus.REFUNDED);
        String refundLog = String.format("[REFUNDED at %s by %s] Reason: %s",
                LocalDateTime.now(), SecurityUtils.getCurrentUserEmail(), request.getReason().trim());
        payment.setRawWebhookPayload(
                payment.getRawWebhookPayload() != null
                        ? payment.getRawWebhookPayload() + "\n" + refundLog
                        : refundLog
        );
        Payment saved = paymentRepository.save(payment);

        // Đẩy thông báo hoàn tiền vào hàng đợi Email bất đồng bộ
        enqueueRefundNotification(order, payment, request.getReason().trim());

        return paymentMapper.toDetailResponse(saved);
    }

    // =========================================================================
    // HELPER METHODS
    // =========================================================================

    private void enforceReadPermission(Order order) {
        if (SecurityUtils.getCurrentUserRole() == Role.USER
                && !order.getUser().getId().equals(SecurityUtils.getCurrentUserId())) {
            throw new ApplicationException(ErrorCode.ACCESS_DENIED, "Bạn không có quyền xem giao dịch thanh toán này");
        }
    }

    private void enforceOwnershipOrAdmin(Order order) {
        if (SecurityUtils.getCurrentUserRole() != Role.ADMIN
                && !order.getUser().getId().equals(SecurityUtils.getCurrentUserId())) {
            throw new ApplicationException(ErrorCode.ACCESS_DENIED, "Bạn không có quyền thanh toán cho đơn hàng của người khác");
        }
    }

    private String buildMockGatewayUrl(PaymentProvider provider, Order order) {
        String encodedCode = URLEncoder.encode(order.getOrderCode(), StandardCharsets.UTF_8);
        String baseUrl = switch (provider) {
            case VNPAY -> "https://sandbox.vnpayment.vn/paymentv2/vpcpay.html";
            case MOMO -> "https://test-payment.momo.vn/v2/gateway/pay";
            case STRIPE -> "https://checkout.stripe.com/c/pay";
        };
        return String.format("%s?orderCode=%s&amount=%s", baseUrl, encodedCode, order.getGrandTotal());
    }

    private void enqueueRefundNotification(Order order, Payment payment, String reason) {
        String title = String.format("[Order Tracking] Hoàn tiền thành công cho đơn hàng %s", order.getOrderCode());
        String content = String.format(
                "Xin chào %s,\n\nGiao dịch thanh toán cho đơn hàng %s với số tiền %s VND đã được hoàn trả.\nLý do: %s\n\nVui lòng kiểm tra tài khoản ngân hàng hoặc ví điện tử của bạn.",
                order.getRecipientName(),
                order.getOrderCode(),
                payment.getAmount(),
                reason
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
}