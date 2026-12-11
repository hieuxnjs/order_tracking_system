package com.hieu.order_tracking_system.controller;

import com.hieu.order_tracking_system.dto.request.AddressRequest;
import com.hieu.order_tracking_system.dto.response.AddressResponse;
import com.hieu.order_tracking_system.dto.response.BaseResponse;
import com.hieu.order_tracking_system.service.AddressService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/addresses")
@PreAuthorize("hasAnyRole('USER', 'ADMIN')")
@RequiredArgsConstructor
@Tag(name = "Address Management", description = "Quản lý sổ địa chỉ giao hàng của người dùng")
public class AddressController {

    private final AddressService addressService;

    @GetMapping
    @Operation(summary = "Lấy danh sách địa chỉ giao hàng của tài khoản hiện tại")
    public ResponseEntity<BaseResponse<List<AddressResponse>>> getMyAddresses() {
        return ResponseEntity.ok(BaseResponse.ok(addressService.getMyAddresses()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Xem chi tiết một địa chỉ giao hàng")
    public ResponseEntity<BaseResponse<AddressResponse>> getMyAddressById(@PathVariable String id) {
        return ResponseEntity.ok(BaseResponse.ok(addressService.getMyAddressById(id)));
    }

    @PostMapping
    @Operation(summary = "Thêm mới địa chỉ giao hàng")
    public ResponseEntity<BaseResponse<AddressResponse>> createAddress(
            @Valid @RequestBody AddressRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(BaseResponse.created(addressService.createAddress(request), "Thêm địa chỉ thành công"));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Cập nhật thông tin địa chỉ giao hàng")
    public ResponseEntity<BaseResponse<AddressResponse>> updateAddress(
            @PathVariable String id,
            @Valid @RequestBody AddressRequest request) {
        return ResponseEntity.ok(
                BaseResponse.ok(addressService.updateAddress(id, request), "Cập nhật địa chỉ thành công")
        );
    }

    @PatchMapping("/{id}/default")
    @Operation(summary = "Đặt địa chỉ này làm địa chỉ giao hàng mặc định")
    public ResponseEntity<BaseResponse<AddressResponse>> setDefaultAddress(@PathVariable String id) {
        return ResponseEntity.ok(
                BaseResponse.ok(addressService.setDefaultAddress(id), "Đã cập nhật địa chỉ mặc định")
        );
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Xóa mềm địa chỉ giao hàng")
    public ResponseEntity<BaseResponse<Void>> deleteAddress(@PathVariable String id) {
        addressService.deleteAddress(id);
        return ResponseEntity.ok(BaseResponse.ok(null, "Xóa địa chỉ thành công"));
    }
}
