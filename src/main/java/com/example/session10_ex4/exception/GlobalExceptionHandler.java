package com.example.session10_ex4.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * Xử lý BusinessException - Lỗi nghiệp vụ (WARN) - HTTP 400
     * Trả về JSON: {"status": 400, "errorCode": "PROMO_INVALID", "message": "..."}
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Map<String, Object>> handleBusinessException(BusinessException ex) {
        log.warn("Lỗi nghiệp vụ (WARN): [{}] - {}", ex.getErrorCode(), ex.getMessage());

        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("status", 400);
        errorResponse.put("errorCode", ex.getErrorCode());
        errorResponse.put("message", ex.getMessage());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }

    /**
     * Xử lý Validation Exception - Lỗi dữ liệu đầu vào (WARN) - HTTP 400
     * Trả về JSON: {"status": 400, "errorCode": "VALIDATION_FAILED", "message": "..."}
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationException(MethodArgumentNotValidException ex) {
        BindingResult bindingResult = ex.getBindingResult();
        String errorMsg = bindingResult.getFieldErrors().stream()
                .map(error -> String.format("%s: %s", error.getField(), error.getDefaultMessage()))
                .collect(Collectors.joining(", "));

        log.warn("Lỗi Validation đầu vào (WARN): {}", errorMsg);

        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("status", 400);
        errorResponse.put("errorCode", "VALIDATION_FAILED");
        errorResponse.put("message", errorMsg);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }

    /**
     * Xử lý tất cả Exception không xác định - Lỗi hệ thống (ERROR) - HTTP 500
     * Ẩn hoàn toàn Stack Trace với Client, chỉ log ERROR kèm Stack Trace phía Server.
     * Trả về JSON: {"status": 500, "message": "Lỗi máy chủ nội bộ. Vui lòng liên hệ quản trị viên"}
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGenericException(Exception ex) {
        log.error("Lỗi hệ thống nghiêm trọng (ERROR): {}", ex.getMessage(), ex);

        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("status", 500);
        errorResponse.put("message", "Lỗi máy chủ nội bộ. Vui lòng liên hệ quản trị viên");

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }
}
