package com.hieu.order_tracking_system.service;

import com.hieu.order_tracking_system.dto.request.InitiatePaymentRequest;
import com.hieu.order_tracking_system.dto.request.PaymentWebhookRequest;
import com.hieu.order_tracking_system.dto.request.RefundPaymentRequest;
import com.hieu.order_tracking_system.dto.response.OrderDetailResponse;
import com.hieu.order_tracking_system.dto.response.PageResponse;
import com.hieu.order_tracking_system.dto.response.PaymentDetailResponse;
import com.hieu.order_tracking_system.dto.response.PaymentInitiateResponse;
import com.hieu.order_tracking_system.enums.PaymentMethod;
import com.hieu.order_tracking_system.enums.PaymentProvider;
import com.hieu.order_tracking_system.enums.PaymentStatus;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface PaymentService {
    PaymentInitiateResponse initiateOnlinePayment(String orderId, InitiatePaymentRequest request, String clientIp);
    OrderDetailResponse handleVnPayReturn(Map<String, String> params);
    OrderDetailResponse handlePaymentWebhook(PaymentWebhookRequest request);
    List<PaymentDetailResponse> getPaymentsByOrderId(String orderId);
    PaymentDetailResponse getPaymentById(String paymentId);
    PageResponse<PaymentDetailResponse> searchPayments(
            String keyword,
            PaymentMethod paymentMethod,
            PaymentProvider paymentProvider,
            PaymentStatus paymentStatus,
            LocalDateTime fromDate,
            LocalDateTime toDate,
            Pageable pageable
    );
    PaymentDetailResponse confirmCodPayment(String paymentId);
    PaymentDetailResponse refundPayment(String paymentId, RefundPaymentRequest request);
}