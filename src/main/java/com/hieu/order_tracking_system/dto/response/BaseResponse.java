package com.hieu.order_tracking_system.dto.response;

public record BaseResponse<T>(
        T data,
        MetaData metaData
) {
    public static <T> BaseResponse<T> success(
            T data,
            String message
    ) {
        return new BaseResponse<>(
                data,
                MetaData.success(message)
        );
    }

    public static <T> BaseResponse<T> failure(
            String message
    ) {
        return new BaseResponse<>(
                null,
                MetaData.failure(message)
        );
    }
}
