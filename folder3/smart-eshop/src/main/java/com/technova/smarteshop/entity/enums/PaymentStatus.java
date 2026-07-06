package com.technova.smarteshop.entity.enums;

/**
 * Enum trạng thái thanh toán của đơn hàng.
 *
 * @author TechNova Development Team
 */
public enum PaymentStatus {
    /** Chưa thanh toán hoặc đang chờ xác nhận từ cổng thanh toán */
    PENDING,
    /** Đã thanh toán thành công */
    PAID,
    /** Thanh toán thất bại hoặc bị từ chối */
    FAILED
}
