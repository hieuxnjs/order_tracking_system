package com.hieu.order_tracking_system.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
public class DeliveryConfirmReq implements Serializable {
    private String proofImageUrl;
    private String signatureImageUrl;
    private String location;
    private String note;
}
