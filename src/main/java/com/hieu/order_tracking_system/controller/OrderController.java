package com.hieu.order_tracking_system.controller;

import com.hieu.order_tracking_system.dto.request.CancelOrderRequest;
import com.hieu.order_tracking_system.dto.request.CreateOrderRequest;
import com.hieu.order_tracking_system.dto.request.UpdateOrderStatusRequest;
import com.hieu.order_tracking_system.dto.response.BaseResponse;
import com.hieu.order_tracking_system.dto.response.OrderDetailResponse;
import com.hieu.order_tracking_system.dto.response.OrderSummaryResponse;
import com.hieu.order_tracking_system.dto.response.PageResponse;
import com.hieu.order_tracking_system.enums.CarrierCode;
import com.hieu.order_tracking_system.enums.OrderStatus;
import com.hieu.order_tracking_system.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
@Tag(name = "Order & Tracking Management", description = "Đặt hàng (Pessimistic Lock + Coupon Retry), quản lý trạng thái State Machine và hành trình vận đơn")
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @Operation(summary = "Tạo đơn hàng mới từ các sản phẩm đã chọn trong giỏ hàng")
    public ResponseEntity<BaseResponse<OrderDetailResponse>> createOrder(
            @Valid @RequestBody CreateOrderRequest request) {
        OrderDetailResponse response = orderService.createOrder(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(BaseResponse.created(response, "Đặt hàng thành công"));
    }

    @GetMapping("/my-orders")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @Operation(summary = "Xem danh sách đơn hàng của tài khoản hiện tại")
    public ResponseEntity<BaseResponse<PageResponse<OrderSummaryResponse>>> getMyOrders(
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(
                Math.max(page, 0),
                Math.min(Math.max(size, 1), 100),
                Sort.by(Sort.Direction.DESC, "createdAt")
        );
        return ResponseEntity.ok(BaseResponse.ok(orderService.getMyOrders(status, pageable)));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SHIPPER')")
    @Operation(summary = "[ADMIN / SHIPPER] Tìm kiếm và lọc toàn bộ đơn hàng trong hệ thống")
    public ResponseEntity<BaseResponse<PageResponse<OrderSummaryResponse>>> searchOrders(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(required = false) CarrierCode carrierCode,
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
                BaseResponse.ok(orderService.searchOrders(keyword, status, carrierCode, fromDate, toDate, pageable))
        );
    }

    @GetMapping("/{id}")
    @Operation(summary = "Xem chi tiết đơn hàng, thanh toán và timeline hành trình vận đơn")
    public ResponseEntity<BaseResponse<OrderDetailResponse>> getOrderDetail(@PathVariable String id) {
        return ResponseEntity.ok(BaseResponse.ok(orderService.getOrderDetail(id)));
    }

    @GetMapping("/tracking/{trackingNumber}")
    @Operation(summary = "Tra cứu chi tiết hành trình đơn hàng theo mã vận đơn")
    public ResponseEntity<BaseResponse<OrderDetailResponse>> trackOrderByTrackingNumber(
            @PathVariable String trackingNumber) {
        return ResponseEntity.ok(BaseResponse.ok(orderService.trackOrderByTrackingNumber(trackingNumber)));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'SHIPPER')")
    @Operation(summary = "[ADMIN / SHIPPER] Cập nhật trạng thái đơn hàng theo State Machine & ghi TrackingLog")
    public ResponseEntity<BaseResponse<OrderDetailResponse>> updateOrderStatus(
            @PathVariable String id,
            @Valid @RequestBody UpdateOrderStatusRequest request) {
        return ResponseEntity.ok(
                BaseResponse.ok(
                        orderService.updateOrderStatus(id, request),
                        "Cập nhật trạng thái đơn hàng thành công"
                )
        );
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @Operation(summary = "Hủy đơn hàng (khi đang AWAITING_PAYMENT hoặc PENDING) và tự động hoàn kho")
    public ResponseEntity<BaseResponse<OrderDetailResponse>> cancelMyOrder(
            @PathVariable String id,
            @Valid @RequestBody(required = false) CancelOrderRequest request) {
        return ResponseEntity.ok(
                BaseResponse.ok(orderService.cancelMyOrder(id, request), "Hủy đơn hàng thành công")
        );
    }
}