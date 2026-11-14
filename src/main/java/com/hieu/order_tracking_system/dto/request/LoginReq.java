package com.hieu.order_tracking_system.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
public class LoginReq implements Serializable {
    private String identifier;
    private String password;
    private String role;
}
