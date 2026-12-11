package com.hieu.order_tracking_system.service;

import com.hieu.order_tracking_system.dto.request.CreateReviewRequest;
import com.hieu.order_tracking_system.dto.request.UpdateReviewRequest;
import com.hieu.order_tracking_system.dto.response.PageResponse;
import com.hieu.order_tracking_system.dto.response.ProductRatingSummaryResponse;
import com.hieu.order_tracking_system.dto.response.ReviewResponse;
import org.springframework.data.domain.Pageable;

public interface ReviewService {
    PageResponse<ReviewResponse> getProductReviews(String productId, Integer rating, Pageable pageable);
    ProductRatingSummaryResponse getProductRatingSummary(String productId);
    PageResponse<ReviewResponse> getMyReviews(Pageable pageable);
    ReviewResponse createReview(CreateReviewRequest request);
    ReviewResponse updateReview(String reviewId, UpdateReviewRequest request);
    void deleteReview(String reviewId);
}