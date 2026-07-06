package com.technova.smarteshop.exception;

import com.technova.smarteshop.dto.common.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AccountLockedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.HashMap;
import java.util.Map;

/**
 * Global Exception Handler - Xử lý tập trung tất cả exception trong ứng dụng.
 *
 * <p>Đảm bảo:
 * <ul>
 *   <li>Format response nhất quán dùng {@link ApiResponse}</li>
 *   <li>HTTP status code đúng chuẩn RESTful</li>
 *   <li>Log đầy đủ để debug nhưng không lộ thông tin nhạy cảm ra client</li>
 * </ul>
 *
 * @author TechNova Development Team
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * Xử lý ResourceNotFoundException - Trả về 404.
     *
     * @param ex exception
     * @return ResponseEntity 404 với thông báo lỗi
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleResourceNotFound(ResourceNotFoundException ex) {
        log.warn("Resource not found: {}", ex.getMessage());
        return ResponseEntity
            .status(HttpStatus.NOT_FOUND)
            .body(ApiResponse.error(ex.getMessage()));
    }

    /**
     * Xử lý BadRequestException - Trả về 400.
     *
     * @param ex exception
     * @return ResponseEntity 400 với thông báo lỗi nghiệp vụ
     */
    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ApiResponse<Void>> handleBadRequest(BadRequestException ex) {
        log.warn("Bad request: {}", ex.getMessage());
        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(ApiResponse.error(ex.getMessage()));
    }

    /**
     * Xử lý ForbiddenException - Trả về 403.
     *
     * @param ex exception
     * @return ResponseEntity 403
     */
    @ExceptionHandler(ForbiddenException.class)
    public ResponseEntity<ApiResponse<Void>> handleForbidden(ForbiddenException ex) {
        log.warn("Access forbidden: {}", ex.getMessage());
        return ResponseEntity
            .status(HttpStatus.FORBIDDEN)
            .body(ApiResponse.error(ex.getMessage()));
    }

    /**
     * Xử lý InsufficientStockException - Trả về 400 với thông báo hết hàng.
     *
     * @param ex exception
     * @return ResponseEntity 400
     */
    @ExceptionHandler(InsufficientStockException.class)
    public ResponseEntity<ApiResponse<Void>> handleInsufficientStock(InsufficientStockException ex) {
        log.warn("Insufficient stock: {}", ex.getMessage());
        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(ApiResponse.error(ex.getMessage()));
    }

    /**
     * Xử lý Validation Exception từ @Valid - Trả về 400 với danh sách lỗi chi tiết.
     *
     * @param ex MethodArgumentNotValidException từ Bean Validation
     * @return ResponseEntity 400 với map lỗi {field: message}
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Map<String, String>>> handleValidationErrors(
        MethodArgumentNotValidException ex
    ) {
        // Thu thập tất cả lỗi validation theo từng field
        Map<String, String> errors = new HashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            errors.put(error.getField(), error.getDefaultMessage());
        }

        log.warn("Validation failed: {}", errors);
        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(ApiResponse.<Map<String, String>>builder()
                .success(false)
                .message("Dữ liệu đầu vào không hợp lệ")
                .data(errors)
                .build());
    }

    /**
     * Xử lý Spring Security AccessDeniedException - Trả về 403.
     *
     * @param ex exception từ Security
     * @return ResponseEntity với cấu trúc lỗi JSON 403 chuẩn
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, Object>> handleAccessDenied(
        AccessDeniedException ex, 
        jakarta.servlet.http.HttpServletRequest request
    ) {
        log.warn("Access denied by Spring Security: {}", ex.getMessage());
        Map<String, Object> body = new java.util.LinkedHashMap<>();
        body.put("timestamp", java.time.Instant.now().toString());
        body.put("status", HttpStatus.FORBIDDEN.value());
        body.put("error", "Forbidden");
        body.put("message", "Bạn không có quyền thực hiện thao tác này");
        body.put("path", request.getRequestURI());
        
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
    }

    /**
     * Xử lý Authentication Exception - Trả về 401.
     *
     * @param ex exception xác thực
     * @return ResponseEntity với cấu trúc lỗi JSON 401 chuẩn
     */
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<Map<String, Object>> handleAuthentication(
        AuthenticationException ex,
        jakarta.servlet.http.HttpServletRequest request
    ) {
        String message;
        if (ex instanceof BadCredentialsException) {
            message = "Email hoặc mật khẩu không chính xác";
        } else if (ex instanceof AccountLockedException) {
            message = "Tài khoản tạm thời bị khóa do đăng nhập sai nhiều lần. Vui lòng thử lại sau 15 phút";
        } else if (ex instanceof DisabledException) {
            message = "Tài khoản của bạn đã bị vô hiệu hóa. Vui lòng liên hệ bộ phận hỗ trợ";
        } else {
            message = "Phiên đăng nhập không hợp lệ. Vui lòng đăng nhập lại";
        }

        log.warn("Authentication failed: {} - {}", ex.getClass().getSimpleName(), ex.getMessage());
        
        Map<String, Object> body = new java.util.LinkedHashMap<>();
        body.put("timestamp", java.time.Instant.now().toString());
        body.put("status", HttpStatus.UNAUTHORIZED.value());
        body.put("error", "Unauthorized");
        body.put("message", message);
        body.put("path", request.getRequestURI());

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(body);
    }

    /**
     * Xử lý DataIntegrityViolationException (Unique constraint violation) - Trả về 409 Conflict.
     *
     * @param ex exception từ DB constraint
     * @return ResponseEntity 409
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResponse<Void>> handleDataIntegrity(DataIntegrityViolationException ex) {
        log.error("Data integrity violation: {}", ex.getMessage());
        // Không lộ chi tiết DB error ra client
        return ResponseEntity
            .status(HttpStatus.CONFLICT)
            .body(ApiResponse.error("Dữ liệu đã tồn tại trong hệ thống hoặc vi phạm ràng buộc dữ liệu"));
    }

    /**
     * Xử lý MethodArgumentTypeMismatchException (sai kiểu tham số URL) - Trả về 400.
     *
     * @param ex exception
     * @return ResponseEntity 400
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponse<Void>> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        String message = String.format("Tham số '%s' không hợp lệ", ex.getName());
        log.warn("Type mismatch: {}", ex.getMessage());
        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(ApiResponse.error(message));
    }

    /**
     * Xử lý tất cả exception chưa được xử lý - Trả về 500 Internal Server Error.
     * <b>Quan trọng: Không lộ stack trace hoặc thông tin hệ thống ra client.</b>
     *
     * @param ex exception chưa được handle
     * @return ResponseEntity 500
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleAllUncaughtExceptions(Exception ex) {
        // Log đầy đủ error để debug, nhưng không trả về client
        log.error("Unexpected error occurred: {}", ex.getMessage(), ex);
        return ResponseEntity
            .status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(ApiResponse.error("Hệ thống đang gặp sự cố. Vui lòng thử lại sau"));
    }
}
