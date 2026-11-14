package com.hieu.order_tracking_system.controller;

import com.hieu.order_tracking_system.dto.request.CreateReturnReq;
import com.hieu.order_tracking_system.dto.response.BaseResponse;
import com.hieu.order_tracking_system.dto.response.PageResponse;
import com.hieu.order_tracking_system.dto.response.ReturnRes;
import com.hieu.order_tracking_system.service.ReturnService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/returns")
@RequiredArgsConstructor
public class ReturnController {

    private final ReturnService returnService;

    // API: Người mua gửi yêu cầu trả hàng
    @PreAuthorize("hasRole('BUYER')")
    @PostMapping
    public ResponseEntity<BaseResponse<ReturnRes>> createReturnRequest(@Valid @RequestBody CreateReturnReq request, Principal principal) {
        String email = principal.getName();
        ReturnRes response = returnService.createReturnRequest(email, request);
        return ResponseEntity.ok(BaseResponse.success(response, "Tạo yêu cầu hoàn trả thành công"));
    }

    // API: Lấy danh sách trả hàng theo userId
    @PreAuthorize("hasRole('BUYER')")
    @GetMapping("/user/{userId}")
    public ResponseEntity<BaseResponse<List<ReturnRes>>> getReturnsByUserId(@PathVariable String userId, Principal principal) {
        String email = principal.getName();
        List<ReturnRes> responses = returnService.getReturnsByUserId(email, userId);
        return ResponseEntity.ok(BaseResponse.success(responses, "Lấy danh sách thành công"));
    }

    // API: Lấy danh sách trả hàng theo OrderId
    @PreAuthorize("hasAnyRole('BUYER', 'SELLER')")
    @GetMapping("/order/{orderId}")
    public ResponseEntity<BaseResponse<List<ReturnRes>>> getReturnsByOrderId(@PathVariable String orderId, Principal principal) {
        String email = principal.getName();
        List<ReturnRes> responses = returnService.getReturnsByOrderId(email, orderId);
        return ResponseEntity.ok(BaseResponse.success(responses, "Lấy danh sách thành công"));
    }

    // API : lấy toàn bộ danh sách yêu cầu trả hàng
    @PreAuthorize("hasRole('SELLER')")
    @GetMapping
    public ResponseEntity<BaseResponse<PageResponse<ReturnRes>>> getAllReturns(@RequestParam(value = "page", defaultValue = "0") int page, @RequestParam(value = "size", defaultValue = "10") int size) {
        PageResponse<ReturnRes> response = returnService.getAllReturns(page, size);
        return ResponseEntity.ok(BaseResponse.success(response, "Lấy danh sách thành công"));
    }

    // API : Cập nhật trạng thái đơn trả
    @PreAuthorize("hasRole('SELLER')")
    @PutMapping("/{returnId}/status")
    public ResponseEntity<BaseResponse<ReturnRes>> updateReturnStatus(@PathVariable String returnId, @RequestParam("status") String status) {
        ReturnRes response = returnService.updateReturnStatus(returnId, status);
        return ResponseEntity.ok(BaseResponse.success(response, "Cập nhật trạng thái thành công"));
    }

    // API : xem chi tiết yêu cầu trả hàng
    @PreAuthorize("hasAnyRole('BUYER', 'SELLER')")
    @GetMapping("/{returnId}")
    public ResponseEntity<BaseResponse<ReturnRes>> getReturnById(@PathVariable("returnId") String returnId, Principal principal) {
        String email = principal.getName();
        ReturnRes response = returnService.getReturnById(email, returnId);
        return ResponseEntity.ok(BaseResponse.success(response, "Lấy chi tiết trả hàng thành công"));
    }
}
