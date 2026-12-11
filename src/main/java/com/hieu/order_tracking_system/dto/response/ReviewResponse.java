package com.hieu.order_tracking_system.dto.response;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReviewResponse {
    private String id;
    private String productId;
    private String productName;
    private String orderItemId;
    private String variantName;       // Lấy từ snapshot orderItem để hiển thị "Phân loại hàng đã mua"
    private String userId;
    private String reviewerName;
    private String reviewerAvatarUrl;
    private Integer rating;
    private String comment;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}