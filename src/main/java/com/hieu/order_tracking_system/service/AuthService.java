package com.hieu.order_tracking_system.service;

import com.hieu.order_tracking_system.dto.request.RegisterReq;
import com.hieu.order_tracking_system.dto.response.UserRes;

public interface AuthService {
    UserRes register(RegisterReq request);
    UserRes getCurrentUserInfo(String email);
}
