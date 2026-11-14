package com.hieu.order_tracking_system.mapper;

import com.hieu.order_tracking_system.dto.response.UserRes;
import com.hieu.order_tracking_system.entity.User;
import org.springframework.stereotype.Component;

@Component
public class AuthMapper {
    public UserRes toUserRes(User entity) {
        if (entity == null) {
            return null;
        }

        UserRes res = new UserRes();
        res.setId(entity.getId());
        res.setEmail(entity.getEmail());
        res.setFullName(entity.getFullName());
        res.setPhone(entity.getPhone());

        if (entity.getRole() != null) {
            res.setRole(entity.getRole().name());
        }

        if (entity.getStatus() != null) {
            res.setStatus(entity.getStatus().name());
        }

        return res;
    }
}
