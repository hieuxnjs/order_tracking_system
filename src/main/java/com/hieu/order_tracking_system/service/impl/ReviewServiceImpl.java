package com.hieu.order_tracking_system.service.impl;

import com.hieu.order_tracking_system.dto.request.CreateReviewRequest;
import com.hieu.order_tracking_system.dto.request.UpdateReviewRequest;
import com.hieu.order_tracking_system.dto.response.PageResponse;
import com.hieu.order_tracking_system.dto.response.ProductRatingSummaryResponse;
import com.hieu.order_tracking_system.dto.response.ReviewResponse;
import com.hieu.order_tracking_system.entity.Order;
import com.hieu.order_tracking_system.entity.OrderItem;
import com.hieu.order_tracking_system.entity.Product;
import com.hieu.order_tracking_system.entity.Review;
import com.hieu.order_tracking_system.enums.OrderStatus;
import com.hieu.order_tracking_system.enums.Role;
import com.hieu.order_tracking_system.exception.ApplicationException;
import com.hieu.order_tracking_system.exception.ErrorCode;
import com.hieu.order_tracking_system.mapper.ReviewMapper;
import com.hieu.order_tracking_system.repository.OrderItemRepository;
import com.hieu.order_tracking_system.repository.ProductRepository;
import com.hieu.order_tracking_system.repository.ReviewRepository;
import com.hieu.order_tracking_system.security.SecurityUtils;
import com.hieu.order_tracking_system.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductRepository productRepository;
    private final ReviewMapper reviewMapper;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ReviewResponse> getProductReviews(String productId, Integer rating, Pageable pageable) {
        if (productRepository.findByIdAndDeletedFalse(productId).isEmpty()) {
            throw new ApplicationException(ErrorCode.RESOURCE_NOT_FOUND, "Không tìm thấy sản phẩm");
        }
        Page<Review> page = reviewRepository.findActiveByProductId(productId, rating, pageable);
        return PageResponse.from(page.map(reviewMapper::toResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public ProductRatingSummaryResponse getProductRatingSummary(String productId) {
        if (productRepository.findByIdAndDeletedFalse(productId).isEmpty()) {
            throw new ApplicationException(ErrorCode.RESOURCE_NOT_FOUND, "Không tìm thấy sản phẩm");
        }

        Map<Integer, Long> ratingCounts = new LinkedHashMap<>();
        for (int star = 5; star >= 1; star--) {
            ratingCounts.put(star, 0L);
        }

        List<Object[]> rows = reviewRepository.countRatingBreakdownByProductId(productId);
        long totalReviews = 0L;
        long weightedSum = 0L;

        for (Object[] row : rows) {
            int star = ((Number) row[0]).intValue();
            long count = ((Number) row[1]).longValue();
            ratingCounts.put(star, count);
            totalReviews += count;
            weightedSum += (long) star * count;
        }

        double average = totalReviews > 0
                ? Math.round(((double) weightedSum / totalReviews) * 10.0) / 10.0
                : 0.0;

        return ProductRatingSummaryResponse.builder()
                .productId(productId)
                .averageRating(average)
                .totalReviews(totalReviews)
                .ratingCounts(ratingCounts)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ReviewResponse> getMyReviews(Pageable pageable) {
        String userId = SecurityUtils.getCurrentUserId();
        Page<Review> page = reviewRepository.findActiveByUserId(userId, pageable);
        return PageResponse.from(page.map(reviewMapper::toResponse));
    }

    @Override
    @Transactional
    public ReviewResponse createReview(CreateReviewRequest request) {
        String currentUserId = SecurityUtils.getCurrentUserId();

        OrderItem orderItem = orderItemRepository
                .findActiveByIdWithOrderAndProduct(request.getOrderItemId())
                .orElseThrow(() -> new ApplicationException(
                        ErrorCode.RESOURCE_NOT_FOUND,
                        "Không tìm thấy sản phẩm trong đơn hàng"
                ));

        Order order = orderItem.getOrder();
        if (!order.getUser().getId().equals(currentUserId)) {
            throw new ApplicationException(
                    ErrorCode.ACCESS_DENIED,
                    "Bạn chỉ có thể đánh giá sản phẩm thuộc đơn hàng của chính mình"
            );
        }

        if (order.getOrderStatus() != OrderStatus.DELIVERED) {
            throw new ApplicationException(ErrorCode.ORDER_NOT_ELIGIBLE_FOR_REVIEW);
        }

        if (orderItem.getProductVariant() == null || orderItem.getProductVariant().getProduct() == null) {
            throw new ApplicationException(
                    ErrorCode.RESOURCE_NOT_FOUND,
                    "Sản phẩm gốc không còn tồn tại để đánh giá"
            );
        }

        if (reviewRepository.existsByOrderItemId(orderItem.getId())) {
            throw new ApplicationException(ErrorCode.REVIEW_ALREADY_EXISTS);
        }

        Product product = orderItem.getProductVariant().getProduct();
        Review review = Review.builder()
                .product(product)
                .orderItem(orderItem)
                .user(order.getUser())
                .rating(request.getRating())
                .comment(request.getComment() != null ? request.getComment().trim() : null)
                .build();

        return reviewMapper.toResponse(reviewRepository.save(review));
    }

    @Override
    @Transactional
    public ReviewResponse updateReview(String reviewId, UpdateReviewRequest request) {
        Review review = reviewRepository.findActiveByIdWithDetails(reviewId)
                .orElseThrow(() -> new ApplicationException(ErrorCode.RESOURCE_NOT_FOUND, "Không tìm thấy đánh giá"));

        if (!review.getUser().getId().equals(SecurityUtils.getCurrentUserId())) {
            throw new ApplicationException(ErrorCode.ACCESS_DENIED, "Bạn không có quyền chỉnh sửa đánh giá của người khác");
        }

        review.setRating(request.getRating());
        review.setComment(request.getComment() != null ? request.getComment().trim() : null);

        return reviewMapper.toResponse(reviewRepository.save(review));
    }

    @Override
    @Transactional
    public void deleteReview(String reviewId) {
        Review review = reviewRepository.findActiveByIdWithDetails(reviewId)
                .orElseThrow(() -> new ApplicationException(ErrorCode.RESOURCE_NOT_FOUND, "Không tìm thấy đánh giá"));

        boolean isOwner = review.getUser().getId().equals(SecurityUtils.getCurrentUserId());
        boolean isAdmin = SecurityUtils.getCurrentUserRole() == Role.ADMIN;

        if (!isOwner && !isAdmin) {
            throw new ApplicationException(ErrorCode.ACCESS_DENIED, "Bạn không có quyền xóa đánh giá này");
        }

        review.setDeleted(true);
        reviewRepository.save(review);
    }
}