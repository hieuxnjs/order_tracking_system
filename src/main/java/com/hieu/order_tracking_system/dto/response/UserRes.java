package com.hieu.order_tracking_system.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
public class UserRes implements Serializable {
    private String id;
    private String email;
    private String fullName;
    private String phone;
    private String role;
    private String status;
}
