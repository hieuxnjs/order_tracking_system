package com.hieu.order_tracking_system.service.impl;

import com.hieu.order_tracking_system.dto.request.RegisterReq;
import com.hieu.order_tracking_system.dto.response.UserRes;
import com.hieu.order_tracking_system.entity.User;
import com.hieu.order_tracking_system.enums.UserRole;
import com.hieu.order_tracking_system.enums.UserStatus;
import com.hieu.order_tracking_system.exception.AppException;
import com.hieu.order_tracking_system.exception.ErrorCode;
import com.hieu.order_tracking_system.mapper.AuthMapper;
import com.hieu.order_tracking_system.respository.UserRepo;
import com.hieu.order_tracking_system.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepo userRepo;
    private final AuthMapper authMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserRes register(RegisterReq request) {
        if (userRepo.existsByEmail(request.getEmail())) {
            throw new AppException(ErrorCode.BAD_REQUEST);
        }

        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setFullName(request.getFullName());
        user.setPhone(request.getPhone());

        try {
            user.setRole(UserRole.valueOf(request.getRole().toUpperCase()));
        } catch (IllegalArgumentException e) {
            user.setRole(UserRole.BUYER);
        }



        user.setStatus(UserStatus.ACTIVE);
        user.setDeleted(false);

        user = userRepo.save(user);

        return authMapper.toUserRes(user);
    }

    @Override
    public UserRes getCurrentUserInfo(String email) {
        Optional<User> userOpt = userRepo.findByEmail(email);

        if (userOpt.isEmpty()) {
            throw new AppException(ErrorCode.USER_NOT_FOUND);
        }

        return authMapper.toUserRes(userOpt.get());
    }
}
