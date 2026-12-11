package com.hieu.order_tracking_system.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.util.Map;

@Getter
@Builder
public class ProductRatingSummaryResponse {
    private String productId;
    private double averageRating;           // Làm tròn 1 chữ số thập phân (VD: 4.8)
    private long totalReviews;
    private Map<Integer, Long> ratingCounts; // Key 5..1 -> số lượt đánh giá tương ứng
}