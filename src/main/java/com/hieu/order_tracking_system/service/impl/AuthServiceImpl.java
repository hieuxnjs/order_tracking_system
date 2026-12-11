package com.hieu.order_tracking_system.service.impl;

import com.hieu.order_tracking_system.dto.request.*;
import com.hieu.order_tracking_system.dto.response.CloudinaryUploadResult;
import com.hieu.order_tracking_system.dto.response.UserResponse;
import com.hieu.order_tracking_system.entity.Cart;
import com.hieu.order_tracking_system.entity.Notification;
import com.hieu.order_tracking_system.entity.User;
import com.hieu.order_tracking_system.enums.NotificationStatus;
import com.hieu.order_tracking_system.enums.NotificationType;
import com.hieu.order_tracking_system.enums.Role;
import com.hieu.order_tracking_system.enums.UserStatus;
import com.hieu.order_tracking_system.exception.ApplicationException;
import com.hieu.order_tracking_system.exception.ErrorCode;
import com.hieu.order_tracking_system.mapper.UserMapper;
import com.hieu.order_tracking_system.repository.CartRepository;
import com.hieu.order_tracking_system.repository.NotificationRepository;
import com.hieu.order_tracking_system.repository.UserRepository;
import com.hieu.order_tracking_system.security.SecurityUtils;
import com.hieu.order_tracking_system.service.AuthService;
import com.hieu.order_tracking_system.service.CloudinaryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.security.SecureRandom;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private static final String AVATAR_FOLDER = "avatars";
    private static final int OTP_EXPIRATION_MINUTES = 15;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final UserRepository userRepository;
    private final CartRepository cartRepository;
    private final NotificationRepository notificationRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;
    private final CloudinaryService cloudinaryService;

    @Override
    @Transactional
    public UserResponse register(RegisterRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();

        if (userRepository.existsByEmailAndDeletedFalse(normalizedEmail)) {
            throw new ApplicationException(ErrorCode.EMAIL_ALREADY_EXISTS);
        }

        User user = userMapper.toEntity(request);
        user.setEmail(normalizedEmail);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.USER);
        user.setStatus(UserStatus.ACTIVE);

        User savedUser = userRepository.save(user);

        // Khởi tạo sẵn giỏ hàng rỗng cho user mới (quan hệ 1-1)
        Cart cart = Cart.builder().user(savedUser).build();
        cartRepository.save(cart);

        // Đẩy email chào mừng vào hàng đợi Notification
        enqueueNotification(
                savedUser,
                NotificationType.WELCOME,
                "Chào mừng đến với Order Tracking System",
                "Xin chào " + savedUser.getFullName() + ", tài khoản của bạn đã được đăng ký thành công."
        );

        return userMapper.toResponse(savedUser);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getCurrentUserProfile() {
        User currentUser = getCurrentActiveUser();
        return userMapper.toResponse(currentUser);
    }

    @Override
    @Transactional
    public UserResponse updateProfile(UpdateProfileRequest request) {
        User currentUser = getCurrentActiveUser();
        userMapper.updateProfile(currentUser, request);
        User updated = userRepository.save(currentUser);
        return userMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public UserResponse updateAvatar(MultipartFile file) {
        User currentUser = getCurrentActiveUser();
        String oldPublicId = currentUser.getAvatarPublicId();

        // 1. Upload ảnh mới lên Cloudinary trước
        CloudinaryUploadResult uploadResult = cloudinaryService.uploadImage(file, AVATAR_FOLDER);

        try {
            // 2. Cập nhật DB
            currentUser.setAvatarUrl(uploadResult.url());
            currentUser.setAvatarPublicId(uploadResult.publicId());
            User saved = userRepository.save(currentUser);

            // 3. Xóa ảnh cũ trên Cloudinary sau khi lưu DB thành công
            if (StringUtils.hasText(oldPublicId)) {
                cloudinaryService.deleteImage(oldPublicId);
            }
            return userMapper.toResponse(saved);
        } catch (RuntimeException ex) {
            // Rollback thủ công ảnh mới vừa upload nếu lưu DB thất bại
            cloudinaryService.deleteImage(uploadResult.publicId());
            throw ex;
        }
    }

    @Override
    @Transactional
    public UserResponse deleteAvatar() {
        User currentUser = getCurrentActiveUser();
        String oldPublicId = currentUser.getAvatarPublicId();

        currentUser.setAvatarUrl(null);
        currentUser.setAvatarPublicId(null);
        User saved = userRepository.save(currentUser);

        if (StringUtils.hasText(oldPublicId)) {
            cloudinaryService.deleteImage(oldPublicId);
        }
        return userMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void changePassword(ChangePasswordRequest request) {
        User currentUser = getCurrentActiveUser();

        if (!passwordEncoder.matches(request.getCurrentPassword(), currentUser.getPassword())) {
            throw new ApplicationException(ErrorCode.INVALID_PASSWORD);
        }
        if (request.getCurrentPassword().equals(request.getNewPassword())) {
            throw new ApplicationException(
                    ErrorCode.VALIDATION_FAILED,
                    "Mật khẩu mới phải khác mật khẩu hiện tại"
            );
        }

        currentUser.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(currentUser);
    }

    @Override
    @Transactional
    public void forgotPassword(ForgotPasswordRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        User user = userRepository.findByEmailAndDeletedFalse(normalizedEmail)
                .orElseThrow(() -> new ApplicationException(
                        ErrorCode.RESOURCE_NOT_FOUND,
                        "Không tìm thấy tài khoản với email này"
                ));

        String rawOtp = generateSixDigitOtp();
        user.setResetToken(passwordEncoder.encode(rawOtp));
        user.setResetTokenExpiredAt(LocalDateTime.now().plusMinutes(OTP_EXPIRATION_MINUTES));
        userRepository.save(user);

        String content = String.format(
                "Xin chào %s,\n\nMã OTP khôi phục mật khẩu của bạn là: %s\nMã có hiệu lực trong %d phút. Vui lòng không chia sẻ mã này cho bất kỳ ai.",
                user.getFullName(), rawOtp, OTP_EXPIRATION_MINUTES
        );

        enqueueNotification(user, NotificationType.RESET_PASSWORD, "Mã OTP khôi phục mật khẩu", content);
        log.info("Generated reset password OTP and enqueued notification for user={}", normalizedEmail);
    }

    @Override
    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        User user = userRepository.findByEmailAndDeletedFalse(normalizedEmail)
                .orElseThrow(() -> new ApplicationException(ErrorCode.INVALID_RESET_TOKEN));

        boolean isTokenMissing = !StringUtils.hasText(user.getResetToken()) || user.getResetTokenExpiredAt() == null;
        boolean isExpired = !isTokenMissing && user.getResetTokenExpiredAt().isBefore(LocalDateTime.now());

        if (isTokenMissing || isExpired || !passwordEncoder.matches(request.getOtp(), user.getResetToken())) {
            throw new ApplicationException(ErrorCode.INVALID_RESET_TOKEN);
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        // Xóa token sau khi dùng thành công để chống dùng lại (replay)
        user.setResetToken(null);
        user.setResetTokenExpiredAt(null);
        userRepository.save(user);
    }

    private User getCurrentActiveUser() {
        String userId = SecurityUtils.getCurrentUserId();
        return userRepository.findByIdAndDeletedFalse(userId)
                .orElseThrow(() -> new ApplicationException(ErrorCode.RESOURCE_NOT_FOUND, "Tài khoản không tồn tại"));
    }

    private String generateSixDigitOtp() {
        int number = 100000 + SECURE_RANDOM.nextInt(900000);
        return String.valueOf(number);
    }

    private void enqueueNotification(User user, NotificationType type, String title, String content) {
        Notification notification = Notification.builder()
                .user(user)
                .recipient(user.getEmail())
                .notificationType(type)
                .title(title)
                .content(content)
                .notificationStatus(NotificationStatus.PENDING)
                .scheduledAt(LocalDateTime.now())
                .build();
        notificationRepository.save(notification);
    }
}