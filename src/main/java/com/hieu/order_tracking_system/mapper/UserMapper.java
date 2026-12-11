package com.hieu.order_tracking_system.mapper;

import com.hieu.order_tracking_system.dto.request.RegisterRequest;
import com.hieu.order_tracking_system.dto.request.UpdateProfileRequest;
import com.hieu.order_tracking_system.dto.response.UserResponse;
import com.hieu.order_tracking_system.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(config = BaseMapperConfig.class)
public interface UserMapper {

    @Mapping(target = "password", ignore = true) // Luôn mã hóa BCrypt thủ công ở Service
    @Mapping(target = "role", ignore = true)
    @Mapping(target = "status", ignore = true)
    User toEntity(RegisterRequest request);

    void updateProfile(@MappingTarget User user, UpdateProfileRequest request);

    UserResponse toResponse(User user);
}
