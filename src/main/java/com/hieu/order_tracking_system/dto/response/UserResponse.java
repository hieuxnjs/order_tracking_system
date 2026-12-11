package com.hieu.order_tracking_system.dto.response;

import com.hieu.order_tracking_system.enums.Role;
import com.hieu.order_tracking_system.enums.UserStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class UserResponse {
    private String id;
    private String email;
    private String fullName;
    private String phone;
    private String avatarUrl;
    private Role role;
    private UserStatus status;
    private LocalDateTime createdAt;
}
