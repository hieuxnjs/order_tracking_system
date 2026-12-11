package com.hieu.order_tracking_system.controller;

import com.hieu.order_tracking_system.component.VnPayHelper;
import com.hieu.order_tracking_system.dto.request.InitiatePaymentRequest;
import com.hieu.order_tracking_system.dto.request.PaymentWebhookRequest;
import com.hieu.order_tracking_system.dto.request.RefundPaymentRequest;
import com.hieu.order_tracking_system.dto.response.*;
import com.hieu.order_tracking_system.enums.PaymentMethod;
import com.hieu.order_tracking_system.enums.PaymentProvider;
import com.hieu.order_tracking_system.enums.PaymentStatus;
import com.hieu.order_tracking_system.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
@Tag(name = "Payment Management", description = "Khởi tạo thanh toán Online, Webhook cổng thanh toán, đối soát COD và hoàn tiền")
public class PaymentController {

    private final PaymentService paymentService;
    private final VnPayHelper vnPayHelper;

    @PostMapping("/orders/{orderId}/initiate")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @Operation(summary = "Khởi tạo / lấy lại đường dẫn thanh toán Online cho đơn hàng đang chờ thanh toán")
    public ResponseEntity<BaseResponse<PaymentInitiateResponse>> initiateOnlinePayment(
            @PathVariable String orderId,
            @RequestBody(required = false) InitiatePaymentRequest request,
            HttpServletRequest httpRequest) {
        String clientIp = vnPayHelper.extractClientIp(httpRequest);
        return ResponseEntity.ok(BaseResponse.ok(
                paymentService.initiateOnlinePayment(orderId, request, clientIp),
                "Khởi tạo đường dẫn thanh toán thành công"
        ));
    }

    @GetMapping("/webhook/vnpay-return")
    @Operation(summary = "[PUBLIC] Nhận kết quả trả về từ cổng thanh toán VNPAY Sandbox")
    public ResponseEntity<BaseResponse<OrderDetailResponse>> handleVnPayReturn(
            @RequestParam Map<String, String> params) {
        return ResponseEntity.ok(
                BaseResponse.ok(
                        paymentService.handleVnPayReturn(params),
                        "Đã xác thực và cập nhật kết quả thanh toán VNPAY"
                )
        );
    }

    @PostMapping("/webhook/callback")
    @Operation(summary = "[PUBLIC] Webhook nhận kết quả thanh toán từ VNPay / MoMo / Stripe")
    public ResponseEntity<BaseResponse<OrderDetailResponse>> handlePaymentWebhook(
            @Valid @RequestBody PaymentWebhookRequest request) {
        return ResponseEntity.ok(
                BaseResponse.ok(
                        paymentService.handlePaymentWebhook(request),
                        "Xử lý callback thanh toán thành công"
                )
        );
    }

    @GetMapping("/orders/{orderId}")
    @Operation(summary = "Xem thông tin thanh toán theo mã đơn hàng")
    public ResponseEntity<BaseResponse<List<PaymentDetailResponse>>> getPaymentsByOrderId(
            @PathVariable String orderId) {
        return ResponseEntity.ok(BaseResponse.ok(paymentService.getPaymentsByOrderId(orderId)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Xem chi tiết một giao dịch thanh toán")
    public ResponseEntity<BaseResponse<PaymentDetailResponse>> getPaymentById(@PathVariable String id) {
        return ResponseEntity.ok(BaseResponse.ok(paymentService.getPaymentById(id)));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "[ADMIN] Tìm kiếm và lọc toàn bộ giao dịch thanh toán (có phân trang)")
    public ResponseEntity<BaseResponse<PageResponse<PaymentDetailResponse>>> searchPayments(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) PaymentMethod paymentMethod,
            @RequestParam(required = false) PaymentProvider paymentProvider,
            @RequestParam(required = false) PaymentStatus paymentStatus,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime toDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(
                Math.max(page, 0),
                Math.min(Math.max(size, 1), 100),
                Sort.by(Sort.Direction.DESC, "createdAt")
        );
        return ResponseEntity.ok(
                BaseResponse.ok(paymentService.searchPayments(
                        keyword, paymentMethod, paymentProvider, paymentStatus, fromDate, toDate, pageable
                ))
        );
    }

    @PatchMapping("/{id}/confirm-cod")
    @PreAuthorize("hasAnyRole('ADMIN', 'SHIPPER')")
    @Operation(summary = "[ADMIN / SHIPPER] Xác nhận đã thu tiền mặt COD cho đơn hàng")
    public ResponseEntity<BaseResponse<PaymentDetailResponse>> confirmCodPayment(@PathVariable String id) {
        return ResponseEntity.ok(
                BaseResponse.ok(paymentService.confirmCodPayment(id), "Xác nhận thu tiền COD thành công")
        );
    }

    @PatchMapping("/{id}/refund")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "[ADMIN] Xác nhận hoàn tiền cho giao dịch đã thanh toán")
    public ResponseEntity<BaseResponse<PaymentDetailResponse>> refundPayment(
            @PathVariable String id,
            @Valid @RequestBody RefundPaymentRequest request) {
        return ResponseEntity.ok(
                BaseResponse.ok(paymentService.refundPayment(id, request), "Xác nhận hoàn tiền thành công")
        );
    }
}