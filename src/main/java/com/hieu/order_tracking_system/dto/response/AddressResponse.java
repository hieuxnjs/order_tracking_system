package com.hieu.order_tracking_system.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AddressResponse {
    private String id;
    private String recipientName;
    private String recipientPhone;
    private String provinceCity;
    private String wardCommune;
    private String detail;
    private Boolean isDefault;
}