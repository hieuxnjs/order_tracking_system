package com.hieu.order_tracking_system.controller;

import com.hieu.order_tracking_system.dto.request.CreateReturnRequest;
import com.hieu.order_tracking_system.dto.request.UpdateReturnStatusRequest;
import com.hieu.order_tracking_system.dto.response.BaseResponse;
import com.hieu.order_tracking_system.dto.response.PageResponse;
import com.hieu.order_tracking_system.dto.response.ReturnResponse;
import com.hieu.order_tracking_system.enums.ReturnOriginType;
import com.hieu.order_tracking_system.enums.ReturnReason;
import com.hieu.order_tracking_system.enums.ReturnStatus;
import com.hieu.order_tracking_system.service.ReturnService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/returns")
@RequiredArgsConstructor
@Tag(name = "Return & Refund Management", description = "Quản lý yêu cầu hoàn trả hàng, nhập lại tồn kho và hoàn tiền")
public class ReturnController {

    private final ReturnService returnService;

    @PostMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN', 'SHIPPER')")
    @Operation(summary = "Tạo yêu cầu hoàn trả hàng cho đơn đã giao (DELIVERED) hoặc giao thất bại")
    public ResponseEntity<BaseResponse<ReturnResponse>> createReturnRequest(
            @Valid @RequestBody CreateReturnRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(BaseResponse.created(
                        returnService.createReturnRequest(request),
                        "Tạo yêu cầu hoàn trả thành công"
                ));
    }

    @GetMapping("/my-returns")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @Operation(summary = "Xem danh sách yêu cầu hoàn trả của tài khoản hiện tại")
    public ResponseEntity<BaseResponse<PageResponse<ReturnResponse>>> getMyReturns(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(
                Math.max(page, 0),
                Math.min(Math.max(size, 1), 100),
                Sort.by(Sort.Direction.DESC, "createdAt")
        );
        return ResponseEntity.ok(BaseResponse.ok(returnService.getMyReturns(pageable)));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SHIPPER')")
    @Operation(summary = "[ADMIN / SHIPPER] Tra cứu và lọc toàn bộ yêu cầu hoàn trả trong hệ thống")
    public ResponseEntity<BaseResponse<PageResponse<ReturnResponse>>> searchReturns(
            @RequestParam(required = false) ReturnStatus status,
            @RequestParam(required = false) ReturnOriginType originType,
            @RequestParam(required = false) ReturnReason reason,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(
                Math.max(page, 0),
                Math.min(Math.max(size, 1), 100),
                Sort.by(Sort.Direction.DESC, "createdAt")
        );
        return ResponseEntity.ok(
                BaseResponse.ok(returnService.searchReturns(status, originType, reason, pageable))
        );
    }

    @GetMapping("/{id}")
    @Operation(summary = "Xem chi tiết một yêu cầu hoàn trả")
    public ResponseEntity<BaseResponse<ReturnResponse>> getReturnById(@PathVariable String id) {
        return ResponseEntity.ok(BaseResponse.ok(returnService.getReturnById(id)));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'SHIPPER')")
    @Operation(summary = "[ADMIN / SHIPPER] Cập nhật trạng thái hoàn trả (IN_TRANSIT -> WAREHOUSE_RECEIVED -> RESTOCKED -> REFUNDED)")
    public ResponseEntity<BaseResponse<ReturnResponse>> updateReturnStatus(
            @PathVariable String id,
            @Valid @RequestBody UpdateReturnStatusRequest request) {
        return ResponseEntity.ok(
                BaseResponse.ok(
                        returnService.updateReturnStatus(id, request),
                        "Cập nhật trạng thái hoàn trả thành công"
                )
        );
    }
}