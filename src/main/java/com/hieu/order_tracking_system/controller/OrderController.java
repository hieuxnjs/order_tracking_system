package com.hieu.order_tracking_system.controller;


import com.hieu.order_tracking_system.dto.request.OrderSummaryReq;
import com.hieu.order_tracking_system.dto.request.PlaceOrderReq;
import com.hieu.order_tracking_system.dto.response.*;
import com.hieu.order_tracking_system.service.OrderService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.Principal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;
    // API: Tính toán tạm tính đơn hàng(Oder Summary)
    @PreAuthorize("hasRole('BUYER')")
    @PostMapping("/summary")
    public ResponseEntity<BaseResponse<OrderSummaryRes>> calculateSummary(@Valid @RequestBody OrderSummaryReq request, Principal principal) {
        String email = principal.getName();
        OrderSummaryRes response = orderService.calculateOrderSummary(email, request);
        return ResponseEntity.ok(BaseResponse.success(response, "Tính toán đơn hàng thành công"));
    }

    // API: buyer ấn nút đặt hàng
    @PreAuthorize("hasRole('BUYER')")
    @PostMapping("/place")
    public ResponseEntity<BaseResponse<PlaceOrderRes>> placeOrder(@Valid @RequestBody PlaceOrderReq request, Principal principal) {
        String email = principal.getName();
        PlaceOrderRes response = orderService.placeOrder(email, request);
        return ResponseEntity.ok(BaseResponse.success(response, "Đặt hàng thành công"));
    }

    // api: Xem chi tiết và hành trình đơn hàng
    @PreAuthorize("hasAnyRole('BUYER', 'SELLER', 'ADMIN')")
    @GetMapping("/{orderId}/tracking")
    public ResponseEntity<BaseResponse<OrderTrackingDetailRes>> getOrderTrackingDetails(@PathVariable String orderId, Principal principal) {
        String email = principal.getName();
        OrderTrackingDetailRes response = orderService.getOrderTrackingDetails(orderId, email);
        return ResponseEntity.ok(BaseResponse.success(response, "Lấy thông tin hành trình đơn hàng thành công"));
    }

    // api: thông kê tổng quan
    @PreAuthorize("hasAnyRole('ADMIN', 'SELLER')")
    @GetMapping("/admin/stats")
    public ResponseEntity<BaseResponse<OrderDashboardStatRes>> getStats() {
        OrderDashboardStatRes stats = orderService.getDashboardStats();
        return ResponseEntity.ok(BaseResponse.success(stats, "Lấy thống kê thành công"));
    }

    // api:lấy danh sách đơn hàng
    @PreAuthorize("hasAnyRole('ADMIN', 'SELLER')")
    @GetMapping("/admin")
    public ResponseEntity<BaseResponse<PageResponse<OrderAdminListRes>>> getOrdersForAdmin(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size
    ) {
        PageResponse<OrderAdminListRes> response = orderService.getAdminOrders(page, size);
        return ResponseEntity.ok(BaseResponse.success(response, "Lấy danh sách đơn hàng thành công"));
    }

    //api: xuat file execl
    @PreAuthorize("hasAnyRole('ADMIN', 'SELLER')")
    @GetMapping("/admin/export")
    public void exportOrders(HttpServletResponse response) {
        try {
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");

            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String fileName = URLEncoder.encode("Danh_Sach_Don_Hang_" + timestamp, StandardCharsets.UTF_8).replaceAll("\\+", "%20");
            response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
            orderService.exportOrdersToExcel(response);
        } catch (Exception e) {
            response.reset();
            response.setContentType("application/json");
            response.setCharacterEncoding("utf-8");
            try {
                response.getWriter().println("{ \"code\": 500, \"message\": \"Lỗi xuất file Excel\" }");
            } catch (Exception ignored) {}
        }
    }

    //api thông kê đơn hàng theo ngày
    @PreAuthorize("hasAnyRole('ADMIN', 'SELLER')")
    @GetMapping("/admin/confirm/stats")
    public ResponseEntity<BaseResponse<OrderConfirmStatRes>> getConfirmationStats() {
        return ResponseEntity.ok(BaseResponse.success(orderService.getConfirmationStats(), "Thành công"));
    }

    //api lấy danh sách đơn hàng chưa được duyệt
    @PreAuthorize("hasAnyRole('ADMIN', 'SELLER')")
    @GetMapping("/admin/confirm/pending")
    public ResponseEntity<BaseResponse<PageResponse<OrderConfirmListRes>>> getPendingOrders(
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(BaseResponse.success(orderService.getPendingOrders(page, size), "Thành công"));
    }

    //api xác nhận đơn hàng
    @PreAuthorize("hasAnyRole('ADMIN', 'SELLER')")
    @PutMapping("/admin/{orderId}/confirm")
    public ResponseEntity<BaseResponse<String>> confirmOrder(@PathVariable String orderId, Principal principal) {
        orderService.confirmOrder(orderId, principal.getName());
        return ResponseEntity.ok(BaseResponse.success(null, "Xác nhận đơn hàng thành công"));
    }

 //api từ chối đơn hàng
    @PreAuthorize("hasAnyRole('ADMIN', 'SELLER')")
    @PutMapping("/admin/{orderId}/reject")
    public ResponseEntity<BaseResponse<String>> rejectOrder(@PathVariable String orderId, Principal principal) {
        orderService.rejectOrder(orderId, principal.getName());
        return ResponseEntity.ok(BaseResponse.success(null, "Đã từ chối đơn hàng"));
    }
}
