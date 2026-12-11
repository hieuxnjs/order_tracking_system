package com.hieu.order_tracking_system.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {
    // System & Common
    INTERNAL_SERVER_ERROR("ERR_INTERNAL", "Hệ thống đang gặp sự cố, vui lòng thử lại sau", HttpStatus.INTERNAL_SERVER_ERROR),
    VALIDATION_FAILED("ERR_VALIDATION", "Dữ liệu đầu vào không hợp lệ", HttpStatus.BAD_REQUEST),
    DATA_INTEGRITY_VIOLATION("ERR_DATA_CONFLICT", "Dữ liệu bị trùng lặp hoặc vi phạm ràng buộc", HttpStatus.CONFLICT),
    RESOURCE_NOT_FOUND("ERR_NOT_FOUND", "Không tìm thấy dữ liệu yêu cầu", HttpStatus.NOT_FOUND),
    FILE_TOO_LARGE("ERR_FILE_TOO_LARGE", "Kích thước tệp vượt quá giới hạn cho phép (tối đa 5MB)", HttpStatus.PAYLOAD_TOO_LARGE),
    FILE_UPLOAD_FAILED("ERR_FILE_UPLOAD", "Tải tệp lên Cloudinary thất bại", HttpStatus.INTERNAL_SERVER_ERROR),

    // Security & Auth
    UNAUTHORIZED("ERR_UNAUTHORIZED", "Chưa xác thực hoặc thông tin đăng nhập không chính xác", HttpStatus.UNAUTHORIZED),
    ACCESS_DENIED("ERR_ACCESS_DENIED", "Bạn không có quyền thực hiện thao tác này", HttpStatus.FORBIDDEN),
    ACCOUNT_INACTIVE("ERR_ACCOUNT_INACTIVE", "Tài khoản đã bị khóa hoặc vô hiệu hóa", HttpStatus.FORBIDDEN),
    EMAIL_ALREADY_EXISTS("ERR_EMAIL_EXISTS", "Email đã được đăng ký trong hệ thống", HttpStatus.CONFLICT),
    INVALID_PASSWORD("ERR_INVALID_PASSWORD", "Mật khẩu hiện tại không chính xác", HttpStatus.BAD_REQUEST),
    INVALID_RESET_TOKEN("ERR_INVALID_RESET_TOKEN", "Mã khôi phục mật khẩu không hợp lệ hoặc đã hết hạn", HttpStatus.BAD_REQUEST),

    // Product, Cart & Inventory
    SKU_ALREADY_EXISTS("ERR_SKU_EXISTS", "Mã SKU đã tồn tại", HttpStatus.CONFLICT),
    OUT_OF_STOCK("ERR_OUT_OF_STOCK", "Số lượng tồn kho không đủ để đáp ứng yêu cầu", HttpStatus.BAD_REQUEST),
    CART_EMPTY("ERR_CART_EMPTY", "Giỏ hàng đang trống", HttpStatus.BAD_REQUEST),

    // Coupon & Concurrency
    COUPON_NOT_FOUND("ERR_COUPON_NOT_FOUND", "Không tìm thấy mã giảm giá", HttpStatus.NOT_FOUND),
    COUPON_EXPIRED("ERR_COUPON_EXPIRED", "Mã giảm giá chưa có hiệu lực hoặc đã hết hạn", HttpStatus.BAD_REQUEST),
    COUPON_USAGE_EXCEEDED("ERR_COUPON_EXHAUSTED", "Mã giảm giá đã hết lượt sử dụng", HttpStatus.BAD_REQUEST),
    COUPON_MIN_ORDER_NOT_MET("ERR_COUPON_MIN_ORDER", "Đơn hàng chưa đạt giá trị tối thiểu để áp dụng mã", HttpStatus.BAD_REQUEST),
    CONCURRENT_CONFLICT("ERR_CONCURRENT_CONFLICT", "Xung đột cập nhật đồng thời, vui lòng thử lại", HttpStatus.CONFLICT),

    // Order, Tracking, Review & Return
    INVALID_ORDER_TRANSITION("ERR_INVALID_ORDER_TRANSITION", "Không thể chuyển đổi trạng thái đơn hàng theo luồng này", HttpStatus.BAD_REQUEST),
    ORDER_NOT_ELIGIBLE_FOR_REVIEW("ERR_REVIEW_NOT_ALLOWED", "Chỉ được đánh giá sản phẩm sau khi đơn hàng đã giao thành công", HttpStatus.BAD_REQUEST),
    REVIEW_ALREADY_EXISTS("ERR_REVIEW_EXISTS", "Sản phẩm trong đơn hàng này đã được đánh giá", HttpStatus.CONFLICT),
    RETURN_NOT_ALLOWED("ERR_RETURN_NOT_ALLOWED", "Đơn hàng không đủ điều kiện tạo yêu cầu hoàn trả", HttpStatus.BAD_REQUEST);

    private final String code;
    private final String defaultMessage;
    private final HttpStatus httpStatus;
}