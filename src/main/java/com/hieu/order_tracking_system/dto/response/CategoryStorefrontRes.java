package com.hieu.order_tracking_system.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
public class CategoryStorefrontRes implements Serializable {
    private String categoryId;
    private String name;
}
