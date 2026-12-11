package com.hieu.order_tracking_system.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CategoryTreeResponse {
    private String id;
    private String name;
    private String parentId;
    private String imageUrl;

    @Builder.Default
    private List<CategoryTreeResponse> children = new ArrayList<>();
}
