package com.technova.smarteshop.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Exception ném ra khi người dùng không có quyền thực hiện hành động.
 * Tương ứng với HTTP 403 Forbidden.
 *
 * <p>Khác với 401 Unauthorized (chưa xác thực), 403 nghĩa là đã xác thực
 * nhưng không được phép (ví dụ: Customer truy cập API admin).
 *
 * @author TechNova Development Team
 */
@ResponseStatus(HttpStatus.FORBIDDEN)
public class ForbiddenException extends RuntimeException {

    /**
     * Tạo exception với thông báo lỗi quyền hạn.
     *
     * @param message thông báo mô tả tại sao bị từ chối
     */
    public ForbiddenException(String message) {
        super(message);
    }
}
