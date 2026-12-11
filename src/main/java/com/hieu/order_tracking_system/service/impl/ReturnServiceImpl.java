package com.hieu.order_tracking_system.service.impl;

import com.hieu.order_tracking_system.dto.request.CreateReturnRequest;
import com.hieu.order_tracking_system.dto.request.UpdateReturnStatusRequest;
import com.hieu.order_tracking_system.dto.response.PageResponse;
import com.hieu.order_tracking_system.dto.response.ReturnResponse;
import com.hieu.order_tracking_system.entity.*;
import com.hieu.order_tracking_system.enums.*;
import com.hieu.order_tracking_system.exception.ApplicationException;
import com.hieu.order_tracking_system.exception.ErrorCode;
import com.hieu.order_tracking_system.mapper.ReturnMapper;
import com.hieu.order_tracking_system.repository.*;
import com.hieu.order_tracking_system.security.SecurityUtils;
import com.hieu.order_tracking_system.service.ReturnService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReturnServiceImpl implements ReturnService {

    private final ReturnRepository returnRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ProductVariantRepository productVariantRepository;
    private final PaymentRepository paymentRepository;
    private final TrackingLogRepository trackingLogRepository;
    private final NotificationRepository notificationRepository;
    private final ReturnMapper returnMapper;

    @Override
    @Transactional
    public ReturnResponse createReturnRequest(CreateReturnRequest request) {
        String currentUserId = SecurityUtils.getCurrentUserId();
        Role currentRole = SecurityUtils.getCurrentUserRole();

        Order order = orderRepository.findActiveByIdWithDetails(request.getOrderId())
                .orElseThrow(() -> new ApplicationException(ErrorCode.RESOURCE_NOT_FOUND, "Không tìm thấy đơn hàng"));

        if (returnRepository.existsByOrderIdAndDeletedFalse(order.getId())) {
            throw new ApplicationException(
                    ErrorCode.DATA_INTEGRITY_VIOLATION,
                    "Đơn hàng này đã có yêu cầu hoàn trả đang được xử lý"
            );
        }

        // 1. Xác định nguồn yêu cầu & kiểm tra quyền + trạng thái đơn hợp lệ
        ReturnOriginType originType = resolveOriginType(currentRole, request.getOriginType());

        if (currentRole == Role.USER) {
            if (!order.getUser().getId().equals(currentUserId)) {
                throw new ApplicationException(ErrorCode.ACCESS_DENIED, "Bạn không có quyền tạo hoàn trả cho đơn hàng này");
            }
            if (order.getOrderStatus() != OrderStatus.DELIVERED) {
                throw new ApplicationException(
                        ErrorCode.RETURN_NOT_ALLOWED,
                        "Khách hàng chỉ được tạo yêu cầu hoàn trả sau khi đơn hàng đã giao thành công (DELIVERED)"
                );
            }
        } else {
            // ADMIN / SHIPPER tạo hoàn đơn từ chặng giao thất bại hoặc đang hoàn về kho, hoặc hỗ trợ khách khi đã giao
            boolean validStatus = order.getOrderStatus() == OrderStatus.FAILED
                    || order.getOrderStatus() == OrderStatus.RETURNING
                    || order.getOrderStatus() == OrderStatus.DELIVERED;
            if (!validStatus) {
                throw new ApplicationException(
                        ErrorCode.RETURN_NOT_ALLOWED,
                        "Trạng thái đơn hàng hiện tại (" + order.getOrderStatus() + ") không thể tạo phiếu hoàn trả"
                );
            }
        }

        // 2. Xác định số tiền hoàn (mặc định bằng tiền hàng sau giảm giá, không vượt quá grandTotal)
        BigDecimal refundAmount = resolveRefundAmount(order, request, currentRole);

        if (refundAmount.compareTo(order.getGrandTotal()) > 0) {
            throw new ApplicationException(
                    ErrorCode.VALIDATION_FAILED,
                    "Số tiền hoàn không được vượt quá tổng thanh toán của đơn hàng (" + order.getGrandTotal() + ")"
            );
        }

        User requester = userRepository.findByIdAndDeletedFalse(currentUserId)
                .orElseThrow(() -> new ApplicationException(ErrorCode.RESOURCE_NOT_FOUND, "Tài khoản không tồn tại"));

        Return returnEntity = Return.builder()
                .order(order)
                .user(requester)
                .reason(request.getReason())
                .originType(originType)
                .status(ReturnStatus.REQUESTED)
                .refundAmount(refundAmount)
                .notes(request.getNotes() != null ? request.getNotes().trim() : null)
                .build();

        Return saved = returnRepository.save(returnEntity);

        enqueueReturnNotification(
                order,
                "Tiếp nhận yêu cầu hoàn trả cho đơn hàng " + order.getOrderCode(),
                String.format(
                        "Xin chào %s,\n\nHệ thống đã tiếp nhận yêu cầu hoàn trả cho đơn hàng %s.\nLý do: %s\nSố tiền hoàn dự kiến: %s VND\nTrạng thái: REQUESTED.",
                        order.getRecipientName(),
                        order.getOrderCode(),
                        request.getReason().name(),
                        refundAmount
                )
        );

        return returnMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ReturnResponse> getMyReturns(Pageable pageable) {
        String userId = SecurityUtils.getCurrentUserId();
        Page<Return> page = returnRepository.findActiveByUserId(userId, pageable);
        return PageResponse.from(page.map(returnMapper::toResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ReturnResponse> searchReturns(
            ReturnStatus status,
            ReturnOriginType originType,
            ReturnReason reason,
            Pageable pageable
    ) {
        Page<Return> page = returnRepository.searchActiveReturns(status, originType, reason, pageable);
        return PageResponse.from(page.map(returnMapper::toResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public ReturnResponse getReturnById(String id) {
        Return entity = returnRepository.findActiveByIdWithOrderAndItems(id)
                .orElseThrow(() -> new ApplicationException(ErrorCode.RESOURCE_NOT_FOUND, "Không tìm thấy yêu cầu hoàn trả"));

        if (SecurityUtils.getCurrentUserRole() == Role.USER
                && !entity.getOrder().getUser().getId().equals(SecurityUtils.getCurrentUserId())) {
            throw new ApplicationException(ErrorCode.ACCESS_DENIED, "Bạn không có quyền xem yêu cầu hoàn trả này");
        }
        return returnMapper.toResponse(entity);
    }

    @Override
    @Transactional
    public ReturnResponse updateReturnStatus(String id, UpdateReturnStatusRequest request) {
        Return returnEntity = returnRepository.findActiveByIdWithOrderAndItems(id)
                .orElseThrow(() -> new ApplicationException(ErrorCode.RESOURCE_NOT_FOUND, "Không tìm thấy yêu cầu hoàn trả"));

        ReturnStatus currentStatus = returnEntity.getStatus();
        ReturnStatus newStatus = request.getNewStatus();
        Role currentRole = SecurityUtils.getCurrentUserRole();

        // 1. Validate State Machine
        if (!currentStatus.canTransitionTo(newStatus)) {
            throw new ApplicationException(
                    ErrorCode.INVALID_ORDER_TRANSITION,
                    String.format("Không thể chuyển trạng thái hoàn trả từ %s sang %s", currentStatus, newStatus)
            );
        }

        // 2. Phân quyền: SHIPPER chỉ được nhận hàng hoàn chuyển về kho (IN_TRANSIT)
        if (currentRole == Role.SHIPPER && newStatus != ReturnStatus.IN_TRANSIT) {
            throw new ApplicationException(
                    ErrorCode.ACCESS_DENIED,
                    "Shipper chỉ có quyền cập nhật trạng thái hoàn trả sang IN_TRANSIT"
            );
        }

        Order order = returnEntity.getOrder();
        User actor = userRepository.findByIdAndDeletedFalse(SecurityUtils.getCurrentUserId()).orElse(null);

        if (request.getRefundAmount() != null && currentRole == Role.ADMIN) {
            if (request.getRefundAmount().compareTo(order.getGrandTotal()) > 0) {
                throw new ApplicationException(
                        ErrorCode.VALIDATION_FAILED,
                        "Số tiền hoàn không được vượt quá tổng thanh toán của đơn hàng"
                );
            }
            returnEntity.setRefundAmount(request.getRefundAmount());
        }

        if (StringUtils.hasText(request.getNotes())) {
            String appendedNote = String.format("[%s] %s", newStatus.name(), request.getNotes().trim());
            returnEntity.setNotes(
                    StringUtils.hasText(returnEntity.getNotes())
                            ? returnEntity.getNotes() + "\n" + appendedNote
                            : appendedNote
            );
        }

        returnEntity.setStatus(newStatus);
        Return saved = returnRepository.save(returnEntity);

        // 3. Xử lý nghiệp vụ theo từng mốc hoàn trả
        switch (newStatus) {
            case WAREHOUSE_RECEIVED -> enqueueReturnNotification(
                    order,
                    "Kho đã nhận được hàng hoàn cho đơn " + order.getOrderCode(),
                    String.format("Xin chào %s,\n\nKho đã nhận được kiện hàng hoàn trả của đơn %s và đang kiểm tra trước khi hoàn tiền.",
                            order.getRecipientName(), order.getOrderCode())
            );
            case RESTOCKED -> handleRestockInventory(order, actor);
            case REFUNDED -> handleRefundPayment(order, saved);
            default -> {
                // IN_TRANSIT: chỉ cập nhật trạng thái
            }
        }

        log.info("Updated return id={} for orderCode={} from {} to {} by {}",
                saved.getId(), order.getOrderCode(), currentStatus, newStatus, SecurityUtils.getCurrentUserEmail());

        return returnMapper.toResponse(saved);
    }

    private ReturnOriginType resolveOriginType(Role role, ReturnOriginType requestedOrigin) {
        if (role == Role.USER) {
            return ReturnOriginType.CUSTOMER;
        }
        if (role == Role.SHIPPER) {
            return ReturnOriginType.CARRIER;
        }
        return requestedOrigin != null ? requestedOrigin : ReturnOriginType.CUSTOMER;
    }

    private void handleRestockInventory(Order order, User actor) {
        // Tránh cộng kho 2 lần nếu đơn hàng đã chuyển sang RETURNED trước đó ở OrderService
        if (order.getOrderStatus() == OrderStatus.RETURNED) {
            log.info("Order {} is already RETURNED; skipping duplicate inventory restock", order.getOrderCode());
            return;
        }

        Map<String, Integer> qtyByVariantId = order.getItems().stream()
                .filter(item -> item.getProductVariant() != null)
                .collect(Collectors.groupingBy(
                        item -> item.getProductVariant().getId(),
                        Collectors.summingInt(OrderItem::getQuantity)
                ));

        if (!qtyByVariantId.isEmpty()) {
            List<String> sortedIds = qtyByVariantId.keySet().stream().sorted().toList();
            List<ProductVariant> lockedVariants = productVariantRepository.findAllByIdInForUpdate(sortedIds);
            for (ProductVariant variant : lockedVariants) {
                variant.setQuantityInStock(variant.getQuantityInStock() + qtyByVariantId.getOrDefault(variant.getId(), 0));
            }
            productVariantRepository.saveAll(lockedVariants);
        }

        OrderStatus oldOrderStatus = order.getOrderStatus();
        order.setOrderStatus(OrderStatus.RETURNED);
        orderRepository.save(order);

        TrackingLog trackingLog = TrackingLog.builder()
                .order(order)
                .actor(actor)
                .oldStatus(oldOrderStatus)
                .newStatus(OrderStatus.RETURNED)
                .location("Kho hoàn hàng")
                .description("Kho đã kiểm tra và nhập lại tồn kho từ yêu cầu hoàn trả")
                .build();
        trackingLogRepository.save(trackingLog);
    }

    private void handleRefundPayment(Order order, Return returnEntity) {
        paymentRepository.findFirstByOrderIdAndDeletedFalseOrderByCreatedAtDesc(order.getId())
                .ifPresent(payment -> {
                    if (payment.getPaymentStatus() == PaymentStatus.PAID) {
                        payment.setPaymentStatus(PaymentStatus.REFUNDED);
                        paymentRepository.save(payment);
                    }
                });

        enqueueReturnNotification(
                order,
                "Hoàn tiền thành công cho đơn hàng " + order.getOrderCode(),
                String.format(
                        "Xin chào %s,\n\nYêu cầu hoàn trả cho đơn hàng %s đã hoàn tất.\nSố tiền đã hoàn: %s VND.\nCảm ơn bạn đã thông cảm và đồng hành cùng chúng tôi!",
                        order.getRecipientName(),
                        order.getOrderCode(),
                        returnEntity.getRefundAmount()
                )
        );
    }

    private void enqueueReturnNotification(Order order, String title, String content) {
        Notification notification = Notification.builder()
                .order(order)
                .user(order.getUser())
                .recipient(order.getUser().getEmail())
                .notificationType(NotificationType.ORDER_STATUS)
                .title("[Order Tracking] " + title)
                .content(content)
                .notificationStatus(NotificationStatus.PENDING)
                .scheduledAt(LocalDateTime.now())
                .build();
        notificationRepository.save(notification);
    }


    private BigDecimal resolveRefundAmount(Order order, CreateReturnRequest request, Role currentRole) {
        BigDecimal defaultRefund = order.getSubtotal()
                .subtract(order.getDiscountAmount())
                .max(BigDecimal.ZERO);

        BigDecimal refundAmount = (request.getRefundAmount() != null && currentRole == Role.ADMIN)
                ? request.getRefundAmount()
                : defaultRefund;

        if (refundAmount.compareTo(order.getGrandTotal()) > 0) {
            throw new ApplicationException(
                    ErrorCode.VALIDATION_FAILED,
                    "Số tiền hoàn không được vượt quá tổng thanh toán của đơn hàng (" + order.getGrandTotal() + ")"
            );
        }
        return refundAmount;
    }
}
