package com.technova.smarteshop.entity.enums;

/**
 * Enum định nghĩa các vai trò (Role) trong hệ thống Smart E-Shop.
 * Được dùng trong Spring Security và JWT claims để phân quyền (RBAC).
 *
 * <ul>
 *   <li>{@code CUSTOMER} - Khách hàng mua sắm, chỉ dùng Storefront</li>
 *   <li>{@code WAREHOUSE_STAFF} - Nhân viên kho, CRUD sản phẩm</li>
 *   <li>{@code MANAGER} - Quản lý, xem báo cáo và phân quyền</li>
 *   <li>{@code ADMIN} - Quản trị hệ thống</li>
 * </ul>
 *
 * @author TechNova Development Team
 */
public enum UserRole {
    /** Khách hàng - chỉ mua sắm */
    CUSTOMER,
    /** Nhân viên kho - CRUD sản phẩm, quản lý tồn kho */
    WAREHOUSE_STAFF,
    /** Quản lý - báo cáo doanh thu, phân quyền nhân viên */
    MANAGER,
    /** Admin hệ thống - toàn quyền */
    ADMIN
}
