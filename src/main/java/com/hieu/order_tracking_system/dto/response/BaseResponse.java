package com.hieu.order_tracking_system.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.util.Map;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BaseResponse<T> {

    private boolean success;
    private int status;
    private String errorCode;
    private String message;
    private T data;
    private Map<String, String> fieldErrors;

    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();

    public static <T> BaseResponse<T> ok(T data, String message) {
        return BaseResponse.<T>builder()
                .success(true)
                .status(HttpStatus.OK.value())
                .message(message)
                .data(data)
                .build();
    }

    public static <T> BaseResponse<T> ok(T data) {
        return ok(data, "Thành công");
    }

    public static <T> BaseResponse<T> created(T data, String message) {
        return BaseResponse.<T>builder()
                .success(true)
                .status(HttpStatus.CREATED.value())
                .message(message)
                .data(data)
                .build();
    }

    public static BaseResponse<Void> error(HttpStatus status, String errorCode, String message) {
        return BaseResponse.<Void>builder()
                .success(false)
                .status(status.value())
                .errorCode(errorCode)
                .message(message)
                .build();
    }

    public static BaseResponse<Void> validationError(String errorCode, String message, Map<String, String> fieldErrors) {
        return BaseResponse.<Void>builder()
                .success(false)
                .status(HttpStatus.BAD_REQUEST.value())
                .errorCode(errorCode)
                .message(message)
                .fieldErrors(fieldErrors)
                .build();
    }
}
