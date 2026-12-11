package com.hieu.order_tracking_system.service;

import com.hieu.order_tracking_system.dto.request.*;
import com.hieu.order_tracking_system.dto.response.UserResponse;
import org.springframework.web.multipart.MultipartFile;

public interface AuthService {
    UserResponse register(RegisterRequest request);
    UserResponse getCurrentUserProfile();
    UserResponse updateProfile(UpdateProfileRequest request);
    UserResponse updateAvatar(MultipartFile file);
    UserResponse deleteAvatar();
    void changePassword(ChangePasswordRequest request);
    void forgotPassword(ForgotPasswordRequest request);
    void resetPassword(ResetPasswordRequest request);
}