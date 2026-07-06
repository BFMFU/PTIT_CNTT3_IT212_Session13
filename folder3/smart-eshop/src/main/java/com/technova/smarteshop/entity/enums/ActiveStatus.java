package com.technova.smarteshop.entity.enums;

/**
 * Enum trạng thái hoạt động chung (dùng cho User và Product).
 *
 * @author TechNova Development Team
 */
public enum ActiveStatus {
    /** Đang hoạt động bình thường */
    ACTIVE,
    /** Đã bị vô hiệu hóa (Soft Delete hoặc khóa tài khoản) */
    INACTIVE
}
