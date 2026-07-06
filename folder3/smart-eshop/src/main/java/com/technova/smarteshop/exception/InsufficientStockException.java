package com.technova.smarteshop.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Exception ném ra khi tồn kho không đủ để thực hiện đơn hàng.
 * Tương ứng với HTTP 400 Bad Request.
 *
 * <p>Trường hợp đặc biệt của over-selling: xảy ra khi 2 người dùng
 * đồng thời đặt sản phẩm còn ít hàng, và transaction thứ 2 thất bại.
 *
 * @author TechNova Development Team
 */
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class InsufficientStockException extends RuntimeException {

    /**
     * Tạo exception với tên sản phẩm và số lượng thiếu.
     *
     * @param productName      tên sản phẩm hết hàng
     * @param requested        số lượng khách yêu cầu
     * @param available        số lượng thực tế còn lại
     */
    public InsufficientStockException(String productName, int requested, int available) {
        super(String.format(
            "Sản phẩm '%s' không đủ tồn kho. Yêu cầu: %d, Còn lại: %d",
            productName, requested, available
        ));
    }

    /**
     * Tạo exception với thông báo tùy chỉnh.
     *
     * @param message thông báo mô tả lỗi tồn kho
     */
    public InsufficientStockException(String message) {
        super(message);
    }
}
