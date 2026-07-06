package com.technova.smarteshop.dto.order;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * DTO cho request đặt hàng ({@code POST /api/v1/orders}).
 * Khách hàng gửi request này để tạo đơn hàng từ giỏ hàng.
 *
 * @author TechNova Development Team
 */
@Getter
@Setter
public class CreateOrderRequest {

    /**
     * Địa chỉ giao hàng thực tế.
     */
    @NotBlank(message = "Địa chỉ giao hàng không được để trống")
    @Size(max = 500, message = "Địa chỉ tối đa 500 ký tự")
    private String shippingAddress;

    /**
     * Số điện thoại nhận hàng thực tế.
     */
    @NotBlank(message = "Số điện thoại giao hàng không được để trống")
    @Pattern(
        regexp = "^(0|\\+84)[3-9][0-9]{8}$",
        message = "Số điện thoại không hợp lệ"
    )
    private String shippingPhone;

    /**
     * Phương thức thanh toán: "COD" hoặc "ONLINE_GATEWAY".
     */
    @NotBlank(message = "Phương thức thanh toán không được để trống")
    @Pattern(
        regexp = "^(COD|ONLINE_GATEWAY)$",
        message = "Phương thức thanh toán phải là COD hoặc ONLINE_GATEWAY"
    )
    private String paymentMethod;

    /**
     * Danh sách sản phẩm trong đơn hàng.
     */
    @NotNull(message = "Danh sách sản phẩm không được để trống")
    @Size(min = 1, message = "Đơn hàng phải có ít nhất 1 sản phẩm")
    @Valid
    private List<OrderItemRequest> items;

    /**
     * DTO cho từng sản phẩm trong đơn hàng.
     */
    @Getter
    @Setter
    public static class OrderItemRequest {

        /**
         * ID sản phẩm.
         */
        @NotNull(message = "ID sản phẩm không được để trống")
        private Long productId;

        /**
         * Số lượng mua - phải >= 1.
         */
        @NotNull(message = "Số lượng không được để trống")
        @Min(value = 1, message = "Số lượng mua tối thiểu là 1")
        @Max(value = 100, message = "Số lượng mua tối đa là 100 mỗi lần")
        private Integer quantity;
    }
}
