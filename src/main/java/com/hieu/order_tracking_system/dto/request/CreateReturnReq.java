package com.hieu.order_tracking_system.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CreateReturnReq implements Serializable {
    private String orderId;
    @NotBlank
    private String reason;
    private String notes;
}
