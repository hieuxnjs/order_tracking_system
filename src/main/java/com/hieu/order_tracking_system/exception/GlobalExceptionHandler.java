package com.hieu.order_tracking_system.exception;

import com.hieu.order_tracking_system.dto.response.BaseResponse;
import com.hieu.order_tracking_system.dto.response.MetaData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    private BaseResponse<Object> buildErrorResponse(Object data, String message) {
        return new BaseResponse<>(data, new MetaData(false, message, LocalDateTime.now()));
    }


    @ExceptionHandler(AppException.class)
    public ResponseEntity<BaseResponse<Object>> handleAppException(AppException ex) {
        log.warn("Business logic error: {}", ex.getMessage());
        ErrorCode errorCode = ex.getErrorCode();

        BaseResponse<Object> response = buildErrorResponse(null, errorCode.getMessage());

        return ResponseEntity
                .status(errorCode.getStatus())
                .body(response);
    }


    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<BaseResponse<Object>> handleValidationException(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error ->
                errors.put(error.getField(), error.getDefaultMessage())
        );

        BaseResponse<Object> response = buildErrorResponse(errors, "Dữ liệu đầu vào không hợp lệ");
        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<BaseResponse<Object>> handleRuntimeException(RuntimeException ex) {
        log.error("Runtime error: ", ex);
        BaseResponse<Object> response = buildErrorResponse(null, "Lỗi xảy ra trong quá trình xử lý");
        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<BaseResponse<Object>> handleGeneralException(Exception ex) {
        log.error("System error: ", ex);
        ErrorCode errorCode = ErrorCode.INTERNAL_SERVER_ERROR;
        BaseResponse<Object> response = buildErrorResponse(null, errorCode.getMessage());
        return ResponseEntity.status(errorCode.getStatus()).body(response);
    }
}