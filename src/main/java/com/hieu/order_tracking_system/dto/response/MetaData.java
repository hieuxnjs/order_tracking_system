package com.hieu.order_tracking_system.dto.response;

import java.time.LocalDateTime;

public record MetaData(
        boolean success,
        String message,
        LocalDateTime timestamp
) {
    public static MetaData success(String message) {
        return new MetaData(
                true,
                message,
                LocalDateTime.now()
        );
    }

    public static MetaData failure(String message) {
        return new MetaData(
                false,
                message,
                LocalDateTime.now()
        );
    }
}
