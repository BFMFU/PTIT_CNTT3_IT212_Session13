package com.technova.smarteshop.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Exception ném ra khi dữ liệu đầu vào vi phạm quy tắc nghiệp vụ.
 * Tương ứng với HTTP 400 Bad Request.
 *
 * <p>Ví dụ: Email đã tồn tại, slug trùng lặp, tồn kho không đủ...
 *
 * @author TechNova Development Team
 */
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class BadRequestException extends RuntimeException {

    /**
     * Tạo exception với thông báo lỗi.
     *
     * @param message thông báo mô tả lỗi nghiệp vụ
     */
    public BadRequestException(String message) {
        super(message);
    }
}
