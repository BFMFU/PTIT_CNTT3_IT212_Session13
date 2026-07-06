package com.technova.smarteshop.dto.common;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;

/**
 * Response Wrapper chuẩn cho tất cả API trong Smart E-Shop.
 *
 * <p>Đảm bảo format JSON nhất quán cho mọi response:
 * <pre>
 * {
 *   "success": true,
 *   "message": "Thao tác thành công",
 *   "data": { ... }
 * }
 * </pre>
 *
 * <p>{@code @JsonInclude(NON_NULL)}: Các field null sẽ không xuất hiện trong JSON response,
 * giữ response gọn gàng (ví dụ: khi không có message, không có data...).
 *
 * @param <T> kiểu dữ liệu của field data
 * @author TechNova Development Team
 */
@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {

    /** Trạng thái xử lý: true = thành công, false = thất bại */
    private final boolean success;

    /** Thông điệp mô tả kết quả (tiếng Việt) */
    private final String message;

    /** Dữ liệu trả về (null nếu là error response) */
    private final T data;

    /**
     * Tạo response thành công có kèm dữ liệu.
     *
     * @param data dữ liệu cần trả về
     * @param <T>  kiểu dữ liệu
     * @return ApiResponse thành công
     */
    public static <T> ApiResponse<T> success(T data) {
        return ApiResponse.<T>builder()
            .success(true)
            .data(data)
            .build();
    }

    /**
     * Tạo response thành công có message và dữ liệu.
     *
     * @param message thông điệp mô tả
     * @param data    dữ liệu cần trả về
     * @param <T>     kiểu dữ liệu
     * @return ApiResponse thành công
     */
    public static <T> ApiResponse<T> success(String message, T data) {
        return ApiResponse.<T>builder()
            .success(true)
            .message(message)
            .data(data)
            .build();
    }

    /**
     * Tạo response thành công chỉ có message (không có data).
     *
     * @param message thông điệp mô tả
     * @return ApiResponse thành công
     */
    public static <T> ApiResponse<T> success(String message) {
        return ApiResponse.<T>builder()
            .success(true)
            .message(message)
            .build();
    }

    /**
     * Tạo response thất bại với thông báo lỗi.
     *
     * @param message thông báo lỗi
     * @param <T>     kiểu dữ liệu
     * @return ApiResponse thất bại
     */
    public static <T> ApiResponse<T> error(String message) {
        return ApiResponse.<T>builder()
            .success(false)
            .message(message)
            .build();
    }
}
