package com.technova.smarteshop.constant;

/**
 * Định nghĩa các hằng số Role người dùng trong hệ thống Smart E-Shop.
 * Sử dụng trong Spring Security và JWT claims.
 *
 * @author TechNova Development Team
 */
public final class AppConstants {

    private AppConstants() {
        // Utility class - không cho phép khởi tạo
    }

    // ===== API PREFIX =====
    public static final String API_PREFIX = "/api/v1";

    // ===== ROLE CONSTANTS =====
    public static final String ROLE_CUSTOMER        = "CUSTOMER";
    public static final String ROLE_WAREHOUSE_STAFF = "WAREHOUSE_STAFF";
    public static final String ROLE_MANAGER         = "MANAGER";
    public static final String ROLE_ADMIN           = "ADMIN";

    // ===== PAGINATION DEFAULTS =====
    public static final int DEFAULT_PAGE_NUMBER = 0;
    public static final int DEFAULT_PAGE_SIZE   = 20;
    public static final int MAX_PAGE_SIZE       = 100;

    // ===== ORDER STATUS =====
    public static final String ORDER_STATUS_PENDING    = "PENDING";
    public static final String ORDER_STATUS_PROCESSING = "PROCESSING";
    public static final String ORDER_STATUS_SHIPPED    = "SHIPPED";
    public static final String ORDER_STATUS_DELIVERED  = "DELIVERED";
    public static final String ORDER_STATUS_CANCELLED  = "CANCELLED";

    // ===== PAYMENT STATUS =====
    public static final String PAYMENT_STATUS_PENDING = "PENDING";
    public static final String PAYMENT_STATUS_PAID    = "PAID";
    public static final String PAYMENT_STATUS_FAILED  = "FAILED";

    // ===== PAYMENT METHOD =====
    public static final String PAYMENT_METHOD_COD            = "COD";
    public static final String PAYMENT_METHOD_ONLINE_GATEWAY = "ONLINE_GATEWAY";

    // ===== PRODUCT STATUS =====
    public static final String PRODUCT_STATUS_ACTIVE   = "ACTIVE";
    public static final String PRODUCT_STATUS_INACTIVE = "INACTIVE";

    // ===== USER STATUS =====
    public static final String USER_STATUS_ACTIVE   = "ACTIVE";
    public static final String USER_STATUS_INACTIVE = "INACTIVE";

    // ===== INVENTORY =====
    /** Ngưỡng tồn kho thấp: dưới 5 sản phẩm cần cảnh báo */
    public static final int LOW_STOCK_THRESHOLD = 5;

    // ===== AUDIT LOG ACTIONS =====
    public static final String AUDIT_ACTION_CREATE_PRODUCT   = "CREATE_PRODUCT";
    public static final String AUDIT_ACTION_UPDATE_PRODUCT   = "UPDATE_PRODUCT";
    public static final String AUDIT_ACTION_DELETE_PRODUCT   = "DELETE_PRODUCT";
    public static final String AUDIT_ACTION_UPDATE_STOCK     = "UPDATE_STOCK";
    public static final String AUDIT_ACTION_GRANT_PERMISSION = "GRANT_PERMISSION";
    public static final String AUDIT_ACTION_CANCEL_ORDER     = "CANCEL_ORDER";

    // ===== SORT OPTIONS =====
    public static final String SORT_PRICE_ASC   = "price_asc";
    public static final String SORT_PRICE_DESC  = "price_desc";
    public static final String SORT_NEWEST      = "newest";
}
