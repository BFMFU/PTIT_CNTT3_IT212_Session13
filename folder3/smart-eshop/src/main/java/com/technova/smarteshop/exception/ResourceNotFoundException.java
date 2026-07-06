package com.technova.smarteshop.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Exception ném ra khi không tìm thấy resource được yêu cầu.
 * Tương ứng với HTTP 404 Not Found.
 *
 * <p>Ví dụ: Sản phẩm không tồn tại, đơn hàng không tìm thấy...
 *
 * @author TechNova Development Team
 */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class ResourceNotFoundException extends RuntimeException {

    /**
     * Tạo exception với thông báo lỗi chi tiết.
     *
     * @param message thông báo mô tả resource nào không tìm thấy
     */
    public ResourceNotFoundException(String message) {
        super(message);
    }

    /**
     * Tạo exception với tên resource, tên field và giá trị tìm kiếm.
     *
     * @param resourceName tên resource (ví dụ: "Sản phẩm")
     * @param fieldName    tên field tìm kiếm (ví dụ: "id", "slug")
     * @param fieldValue   giá trị đã tìm (ví dụ: 101, "iphone-15")
     */
    public ResourceNotFoundException(String resourceName, String fieldName, Object fieldValue) {
        super(String.format("%s không tồn tại với %s: '%s'", resourceName, fieldName, fieldValue));
    }
}
