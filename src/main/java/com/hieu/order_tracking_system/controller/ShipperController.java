package com.hieu.order_tracking_system.controller;

import com.hieu.order_tracking_system.dto.request.DeliveryConfirmReq;
import com.hieu.order_tracking_system.dto.request.DeliveryStatusReq;
import com.hieu.order_tracking_system.dto.response.BaseResponse;
import com.hieu.order_tracking_system.dto.response.ShipperOrderRes;
import com.hieu.order_tracking_system.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/v1/shipper/orders")
@RequiredArgsConstructor
public class ShipperController {
    private final OrderService orderService;

    // api:quet ma tracking number,tt đơn hàng
    @PreAuthorize("hasAnyRole('SHIPPER', 'ADMIN')")
    @GetMapping("/scan")
    public ResponseEntity<BaseResponse<ShipperOrderRes>> scanOrder(@RequestParam("code") String code) {
        return ResponseEntity.ok(BaseResponse.success(orderService.getOrderForShipper(code), "Lấy thông tin đơn hàng thành công"));
    }

    // api:cập nhật trạng thái trung gian
    @PreAuthorize("hasAnyRole('SHIPPER', 'ADMIN')")
    @PutMapping("/{orderId}/status")
    public ResponseEntity<BaseResponse<String>> updateStatus(
            @PathVariable String orderId,
            @RequestBody DeliveryStatusReq req,
            Principal principal) {
        orderService.updateDeliveryStatus(orderId, req, principal.getName());
        return ResponseEntity.ok(BaseResponse.success(null, "Cập nhật trạng thái thành công"));
    }

    // api:hoàn tất giao hàng
    @PreAuthorize("hasAnyRole('SHIPPER', 'ADMIN')")
    @PutMapping("/{orderId}/deliver")
    public ResponseEntity<BaseResponse<String>> completeDelivery(
            @PathVariable String orderId,
            @RequestBody DeliveryConfirmReq req,
            Principal principal) {
        orderService.completeDelivery(orderId, req, principal.getName());
        return ResponseEntity.ok(BaseResponse.success(null, "Hoàn tất giao hàng thành công"));
    }
}
