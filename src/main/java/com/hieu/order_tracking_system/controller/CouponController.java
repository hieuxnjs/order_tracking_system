package com.hieu.order_tracking_system.controller;

import com.hieu.order_tracking_system.dto.request.CouponRequest;
import com.hieu.order_tracking_system.dto.response.BaseResponse;
import com.hieu.order_tracking_system.dto.response.CouponCheckResponse;
import com.hieu.order_tracking_system.dto.response.CouponResponse;
import com.hieu.order_tracking_system.dto.response.PageResponse;
import com.hieu.order_tracking_system.enums.CouponCategory;
import com.hieu.order_tracking_system.service.CouponService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@Validated
@RestController
@RequestMapping("/api/v1/coupons")
@RequiredArgsConstructor
@Tag(name = "Coupon Management", description = "Quản lý và kiểm tra mã giảm giá / miễn phí vận chuyển")
public class CouponController {

    private final CouponService couponService;

    @GetMapping("/available")
    @Operation(summary = "Lấy danh sách mã giảm giá đang có hiệu lực cho người mua")
    public ResponseEntity<BaseResponse<List<CouponResponse>>> getAvailableCoupons(
            @RequestParam(required = false) CouponCategory category) {
        return ResponseEntity.ok(BaseResponse.ok(couponService.getAvailableCoupons(category)));
    }

    @GetMapping("/check")
    @Operation(summary = "Kiểm tra mã giảm giá có hợp lệ với giá trị đơn hàng hiện tại hay không")
    public ResponseEntity<BaseResponse<CouponCheckResponse>> checkCoupon(
            @RequestParam @NotBlank(message = "Mã giảm giá không được để trống") String code,
            @RequestParam @NotNull @DecimalMin("0.00") BigDecimal orderSubtotal,
            @RequestParam(required = false, defaultValue = "0") @DecimalMin("0.00") BigDecimal shippingFee) {
        return ResponseEntity.ok(
                BaseResponse.ok(couponService.checkCoupon(code, orderSubtotal, shippingFee))
        );
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "[ADMIN] Lấy danh sách toàn bộ mã giảm giá (có phân trang)")
    public ResponseEntity<BaseResponse<PageResponse<CouponResponse>>> getAllCoupons(
            @RequestParam(required = false) CouponCategory category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return ResponseEntity.ok(BaseResponse.ok(couponService.getAllCoupons(category, pageable)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "[ADMIN] Xem chi tiết một mã giảm giá")
    public ResponseEntity<BaseResponse<CouponResponse>> getCouponById(@PathVariable String id) {
        return ResponseEntity.ok(BaseResponse.ok(couponService.getCouponById(id)));
    }

    @PostMapping
    @Operation(summary = "[ADMIN] Tạo mã giảm giá mới")
    public ResponseEntity<BaseResponse<CouponResponse>> createCoupon(
            @Valid @RequestBody CouponRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(BaseResponse.created(couponService.createCoupon(request), "Tạo mã giảm giá thành công"));
    }

    @PutMapping("/{id}")
    @Operation(summary = "[ADMIN] Cập nhật mã giảm giá")
    public ResponseEntity<BaseResponse<CouponResponse>> updateCoupon(
            @PathVariable String id,
            @Valid @RequestBody CouponRequest request) {
        return ResponseEntity.ok(
                BaseResponse.ok(couponService.updateCoupon(id, request), "Cập nhật mã giảm giá thành công")
        );
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "[ADMIN] Xóa mềm mã giảm giá")
    public ResponseEntity<BaseResponse<Void>> deleteCoupon(@PathVariable String id) {
        couponService.deleteCoupon(id);
        return ResponseEntity.ok(BaseResponse.ok(null, "Xóa mã giảm giá thành công"));
    }
}