package com.technova.smarteshop.entity.enums;

/**
 * Enum trạng thái đơn hàng trong vòng đời của một Order.
 *
 * <p>Vòng đời hợp lệ:
 * <ul>
 *   <li>COD: PENDING → PROCESSING → SHIPPED → DELIVERED</li>
 *   <li>ONLINE: (sau khi VNPAY callback) PROCESSING → SHIPPED → DELIVERED</li>
 *   <li>Hủy: PENDING/PROCESSING → CANCELLED</li>
 * </ul>
 *
 * @author TechNova Development Team
 */
public enum OrderStatus {
    /** Chờ xử lý - trạng thái khởi tạo khi đặt hàng COD hoặc đang chờ thanh toán online */
    PENDING,
    /** Đang xử lý - đơn hàng đã được xác nhận thanh toán, đang chuẩn bị hàng */
    PROCESSING,
    /** Đang vận chuyển - hàng đã bàn giao cho đơn vị vận chuyển */
    SHIPPED,
    /** Đã giao - đơn hàng đã được giao thành công cho khách */
    DELIVERED,
    /** Đã hủy - đơn hàng bị hủy (do khách hoặc thanh toán thất bại) */
    CANCELLED
}
