package com.hieu.order_tracking_system.controller;

import com.hieu.order_tracking_system.dto.request.RegisterReq;
import com.hieu.order_tracking_system.dto.response.BaseResponse;
import com.hieu.order_tracking_system.dto.response.UserRes;
import com.hieu.order_tracking_system.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    // api:register
    @PostMapping("/register")
    public ResponseEntity<BaseResponse<UserRes>> register(@RequestBody RegisterReq request) {
        UserRes response = authService.register(request);
        return ResponseEntity.ok(BaseResponse.success(response, "Đăng ký tài khoản thành công"));
    }

    // api: lấy tt user hiện tại
    @GetMapping("/me")
    public ResponseEntity<BaseResponse<UserRes>> getCurrentUser(Principal principal) {
        String email = principal.getName();
        UserRes response = authService.getCurrentUserInfo(email);
        return ResponseEntity.ok(BaseResponse.success(response, "Lấy thông tin người dùng thành công"));
    }
}
