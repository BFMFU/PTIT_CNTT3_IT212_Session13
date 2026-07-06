package com.technova.smarteshop.dto.order;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO response thông tin đơn hàng.
 * Dùng cho cả Customer (xem đơn của mình) và Admin (xem tất cả đơn).
 *
 * @author TechNova Development Team
 */
@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OrderResponse {

    /** ID đơn hàng */
    private final Long orderId;

    /** Trạng thái đơn hàng */
    private final String status;

    /** Tổng tiền */
    private final BigDecimal totalAmount;

    /** Phương thức thanh toán */
    private final String paymentMethod;

    /** Trạng thái thanh toán */
    private final String paymentStatus;

    /** Địa chỉ giao hàng */
    private final String shippingAddress;

    /** SĐT nhận hàng */
    private final String shippingPhone;

    /** Thời điểm đặt hàng */
    private final LocalDateTime createdAt;

    /** Thời điểm cập nhật */
    private final LocalDateTime updatedAt;

    /** Thông tin khách hàng (chỉ hiển thị cho admin) */
    private final CustomerInfo customer;

    /** URL thanh toán (chỉ có khi paymentMethod = ONLINE_GATEWAY) */
    private final String paymentUrl;

    /** Danh sách sản phẩm trong đơn */
    private final List<OrderItemResponse> items;

    /**
     * Thông tin khách hàng trong response đơn hàng cho admin.
     */
    @Getter
    @Builder
    public static class CustomerInfo {
        private final Long id;
        private final String name;
        private final String phone;
        private final String email;
    }

    /**
     * Thông tin chi tiết từng sản phẩm trong đơn hàng.
     */
    @Getter
    @Builder
    public static class OrderItemResponse {
        /** Tên sản phẩm (snapshot tại thời điểm mua) */
        private final String productName;
        /** ID sản phẩm */
        private final Long productId;
        /** Số lượng mua */
        private final Integer quantity;
        /** Giá tại thời điểm mua */
        private final BigDecimal unitPrice;
        /** Thành tiền */
        private final BigDecimal subtotal;
    }
}
