package com.hieu.order_tracking_system.exception;

import org.springframework.http.HttpStatus;

public enum ErrorCode {

    BAD_REQUEST(HttpStatus.BAD_REQUEST, "Yêu cầu không hợp lệ"),
    NOT_FOUND(HttpStatus.NOT_FOUND, "Không tìm thấy tài nguyên"),
    INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "Lỗi hệ thống máy chủ"),
    UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "Chưa xác thực tài khoản"),
    FORBIDDEN(HttpStatus.FORBIDDEN, "Không có quyền truy cập"),
    SYSTEM_BUSY_PLEASE_TRY_AGAIN(HttpStatus.SERVICE_UNAVAILABLE, "Hệ thống đang bận, vui lòng thử lại sau!"),

    USER_NOT_FOUND(HttpStatus.NOT_FOUND, "Không tìm thấy người dùng"),
    PRODUCT_NOT_FOUND(HttpStatus.NOT_FOUND, "Không tìm thấy sản phẩm"),
    OUT_OF_STOCK(HttpStatus.BAD_REQUEST, "Sản phẩm đã hết hàng trong kho"),
    ORDER_NOT_FOUND(HttpStatus.NOT_FOUND, "Không tìm thấy đơn hàng"),
    INVALID_ORDER_STATUS(HttpStatus.BAD_REQUEST, "Trạng thái đơn hàng không hợp lệ để chuyển đổi"),
    CART_IS_EMPTY(HttpStatus.BAD_REQUEST, "Giỏ hàng đang trống"),
    COUPON_INVALID(HttpStatus.BAD_REQUEST, "Mã giảm giá không hợp lệ hoặc đã hết hạn");
    private final HttpStatus status;
    private final String message;

    ErrorCode(HttpStatus status, String message) {
        this.status = status;
        this.message = message;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }
}