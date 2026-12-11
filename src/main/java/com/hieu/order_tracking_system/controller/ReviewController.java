package com.hieu.order_tracking_system.controller;

import com.hieu.order_tracking_system.dto.request.CreateReviewRequest;
import com.hieu.order_tracking_system.dto.request.UpdateReviewRequest;
import com.hieu.order_tracking_system.dto.response.BaseResponse;
import com.hieu.order_tracking_system.dto.response.PageResponse;
import com.hieu.order_tracking_system.dto.response.ProductRatingSummaryResponse;
import com.hieu.order_tracking_system.dto.response.ReviewResponse;
import com.hieu.order_tracking_system.service.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/reviews")
@RequiredArgsConstructor
@Tag(name = "Product Review Management", description = "Đánh giá sản phẩm sau khi giao hàng thành công và thống kê điểm sao")
public class ReviewController {

    private final ReviewService reviewService;

    @GetMapping("/products/{productId}")
    @Operation(summary = "[PUBLIC] Xem danh sách đánh giá của một sản phẩm (có lọc theo số sao)")
    public ResponseEntity<BaseResponse<PageResponse<ReviewResponse>>> getProductReviews(
            @PathVariable String productId,
            @RequestParam(required = false) Integer rating,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(
                Math.max(page, 0),
                Math.min(Math.max(size, 1), 100),
                Sort.by(Sort.Direction.DESC, "createdAt")
        );
        return ResponseEntity.ok(
                BaseResponse.ok(reviewService.getProductReviews(productId, rating, pageable))
        );
    }

    @GetMapping("/products/{productId}/summary")
    @Operation(summary = "[PUBLIC] Thống kê điểm trung bình và số lượt đánh giá từ 1 đến 5 sao")
    public ResponseEntity<BaseResponse<ProductRatingSummaryResponse>> getProductRatingSummary(
            @PathVariable String productId) {
        return ResponseEntity.ok(BaseResponse.ok(reviewService.getProductRatingSummary(productId)));
    }

    @GetMapping("/my-reviews")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @Operation(summary = "Xem danh sách đánh giá do tài khoản hiện tại đã gửi")
    public ResponseEntity<BaseResponse<PageResponse<ReviewResponse>>> getMyReviews(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(
                Math.max(page, 0),
                Math.min(Math.max(size, 1), 100),
                Sort.by(Sort.Direction.DESC, "createdAt")
        );
        return ResponseEntity.ok(BaseResponse.ok(reviewService.getMyReviews(pageable)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @Operation(summary = "Gửi đánh giá cho một sản phẩm trong đơn hàng đã giao thành công (DELIVERED)")
    public ResponseEntity<BaseResponse<ReviewResponse>> createReview(
            @Valid @RequestBody CreateReviewRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(BaseResponse.created(reviewService.createReview(request), "Gửi đánh giá sản phẩm thành công"));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @Operation(summary = "Chỉnh sửa đánh giá của bản thân")
    public ResponseEntity<BaseResponse<ReviewResponse>> updateReview(
            @PathVariable String id,
            @Valid @RequestBody UpdateReviewRequest request) {
        return ResponseEntity.ok(
                BaseResponse.ok(reviewService.updateReview(id, request), "Cập nhật đánh giá thành công")
        );
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @Operation(summary = "Xóa mềm đánh giá (chủ đánh giá hoặc ADMIN)")
    public ResponseEntity<BaseResponse<Void>> deleteReview(@PathVariable String id) {
        reviewService.deleteReview(id);
        return ResponseEntity.ok(BaseResponse.ok(null, "Xóa đánh giá thành công"));
    }
}