package com.hieu.order_tracking_system.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UpdateCartItemReq implements Serializable {
    @NotBlank
    private String cartItemId;

    @NotNull
    @Min(value = 0)
    private Integer quantity;
}
