package com.hieu.order_tracking_system.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
public class RegisterReq implements Serializable {
    private String email;
    private String password;
    private String fullName;
    private String phone;
    private String role;
}
