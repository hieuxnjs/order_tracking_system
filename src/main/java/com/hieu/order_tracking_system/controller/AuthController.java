package com.hieu.order_tracking_system.controller;

import com.hieu.order_tracking_system.dto.request.*;
import com.hieu.order_tracking_system.dto.response.BaseResponse;
import com.hieu.order_tracking_system.dto.response.UserResponse;
import com.hieu.order_tracking_system.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication & Profile", description = "Đăng ký, xác thực Basic Auth, hồ sơ cá nhân, ảnh đại diện và mật khẩu")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @Operation(summary = "Đăng ký tài khoản mới (Role USER)")
    public ResponseEntity<BaseResponse<UserResponse>> register(@Valid @RequestBody RegisterRequest request) {
        UserResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(BaseResponse.created(response, "Đăng ký tài khoản thành công"));
    }

    @GetMapping("/me")
    @Operation(summary = "Kiểm tra đăng nhập Basic Auth và lấy thông tin người dùng hiện tại")
    public ResponseEntity<BaseResponse<UserResponse>> getCurrentUser() {
        return ResponseEntity.ok(BaseResponse.ok(authService.getCurrentUserProfile()));
    }

    @PutMapping("/profile")
    @Operation(summary = "Cập nhật thông tin cá nhân (họ tên, số điện thoại)")
    public ResponseEntity<BaseResponse<UserResponse>> updateProfile(
            @Valid @RequestBody UpdateProfileRequest request) {
        return ResponseEntity.ok(
                BaseResponse.ok(authService.updateProfile(request), "Cập nhật thông tin cá nhân thành công")
        );
    }

    @PostMapping(value = "/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Tải lên hoặc thay đổi ảnh đại diện qua Cloudinary")
    public ResponseEntity<BaseResponse<UserResponse>> updateAvatar(
            @RequestPart("file") MultipartFile file) {
        return ResponseEntity.ok(
                BaseResponse.ok(authService.updateAvatar(file), "Cập nhật ảnh đại diện thành công")
        );
    }

    @DeleteMapping("/avatar")
    @Operation(summary = "Xóa ảnh đại diện hiện tại trên Cloudinary")
    public ResponseEntity<BaseResponse<UserResponse>> deleteAvatar() {
        return ResponseEntity.ok(
                BaseResponse.ok(authService.deleteAvatar(), "Xóa ảnh đại diện thành công")
        );
    }

    @PutMapping("/change-password")
    @Operation(summary = "Đổi mật khẩu tài khoản hiện tại")
    public ResponseEntity<BaseResponse<Void>> changePassword(
            @Valid @RequestBody ChangePasswordRequest request) {
        authService.changePassword(request);
        return ResponseEntity.ok(BaseResponse.ok(null, "Đổi mật khẩu thành công"));
    }

    @PostMapping("/forgot-password")
    @Operation(summary = "Yêu cầu gửi mã OTP khôi phục mật khẩu qua Email")
    public ResponseEntity<BaseResponse<Void>> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request) {
        authService.forgotPassword(request);
        return ResponseEntity.ok(
                BaseResponse.ok(null, "Mã OTP khôi phục mật khẩu đã được gửi đến email của bạn")
        );
    }

    @PostMapping("/reset-password")
    @Operation(summary = "Đặt lại mật khẩu mới bằng mã OTP")
    public ResponseEntity<BaseResponse<Void>> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request) {
        authService.resetPassword(request);
        return ResponseEntity.ok(BaseResponse.ok(null, "Đặt lại mật khẩu thành công"));
    }
}