package com.technova.smarteshop.entity.enums;

/**
 * Enum phương thức thanh toán của đơn hàng.
 *
 * @author TechNova Development Team
 */
public enum PaymentMethod {
    /** Thanh toán khi nhận hàng (Cash on Delivery) */
    COD,
    /** Thanh toán trực tuyến qua cổng VNPAY/MoMo */
    ONLINE_GATEWAY
}
