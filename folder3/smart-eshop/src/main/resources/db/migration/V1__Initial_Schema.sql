-- ============================================================
-- Smart E-Shop - Database Migration V1
-- Flyway Migration Script
-- Database: MySQL 8.0+
-- Author: TechNova Development Team
-- ============================================================

SET NAMES utf8mb4;
SET time_zone = '+07:00';

-- ============================================================
-- TABLE: users
-- ============================================================
CREATE TABLE IF NOT EXISTS `users` (
    `id`                     BIGINT          NOT NULL AUTO_INCREMENT,
    `email`                  VARCHAR(150)    NOT NULL,
    `password_hash`          VARCHAR(255)    NOT NULL,
    `name`                   VARCHAR(100)    NOT NULL,
    `phone`                  VARCHAR(20)     NOT NULL,
    `address`                TEXT            NOT NULL,
    `role`                   VARCHAR(20)     NOT NULL DEFAULT 'CUSTOMER'
                             CHECK (`role` IN ('CUSTOMER','WAREHOUSE_STAFF','MANAGER','ADMIN')),
    `status`                 VARCHAR(20)     NOT NULL DEFAULT 'ACTIVE'
                             CHECK (`status` IN ('ACTIVE','INACTIVE')),
    `failed_login_attempts`  INT             NOT NULL DEFAULT 0,
    `lock_time`              DATETIME        NULL,
    `created_at`             DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`             DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_users_email` (`email`),
    INDEX `idx_users_role_status` (`role`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
  COMMENT='Bảng tài khoản người dùng: Khách hàng, Nhân viên kho, Quản lý';

-- ============================================================
-- TABLE: categories
-- ============================================================
CREATE TABLE IF NOT EXISTS `categories` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT,
    `name`        VARCHAR(100) NOT NULL,
    `slug`        VARCHAR(120) NOT NULL,
    `description` TEXT         NULL,
    `created_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_categories_slug` (`slug`),
    INDEX `idx_categories_slug` (`slug`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
  COMMENT='Danh mục sản phẩm: Điện thoại, Laptop...';

-- ============================================================
-- TABLE: products
-- ============================================================
CREATE TABLE IF NOT EXISTS `products` (
    `id`             BIGINT          NOT NULL AUTO_INCREMENT,
    `category_id`    BIGINT          NOT NULL,
    `name`           VARCHAR(255)    NOT NULL,
    `slug`           VARCHAR(255)    NOT NULL,
    `brand`          VARCHAR(50)     NOT NULL,
    `price`          DECIMAL(15, 2)  NOT NULL CHECK (`price` >= 0),
    `stock_quantity` INT             NOT NULL DEFAULT 0 CHECK (`stock_quantity` >= 0),
    `attributes`     JSON            NULL     COMMENT 'Thông số kỹ thuật động dạng JSON',
    `description`    TEXT            NULL,
    `image_url`      VARCHAR(500)    NULL,
    `status`         VARCHAR(20)     NOT NULL DEFAULT 'ACTIVE'
                     CHECK (`status` IN ('ACTIVE','INACTIVE')),
    `created_at`     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_products_slug` (`slug`),
    INDEX `idx_products_slug`           (`slug`),
    INDEX `idx_products_category_price` (`category_id`, `price`),
    INDEX `idx_products_status`         (`status`),
    INDEX `idx_products_brand`          (`brand`),
    FULLTEXT INDEX `idx_products_fulltext` (`name`, `brand`),
    CONSTRAINT `fk_products_category` FOREIGN KEY (`category_id`)
        REFERENCES `categories` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
  COMMENT='Sản phẩm điện tử với thông số kỹ thuật JSON linh hoạt';

-- ============================================================
-- TABLE: orders
-- ============================================================
CREATE TABLE IF NOT EXISTS `orders` (
    `id`               BIGINT         NOT NULL AUTO_INCREMENT,
    `user_id`          BIGINT         NOT NULL,
    `status`           VARCHAR(20)    NOT NULL DEFAULT 'PENDING'
                       CHECK (`status` IN ('PENDING','PROCESSING','SHIPPED','DELIVERED','CANCELLED')),
    `total_amount`     DECIMAL(15, 2) NOT NULL CHECK (`total_amount` >= 0),
    `payment_method`   VARCHAR(20)    NOT NULL
                       CHECK (`payment_method` IN ('COD','ONLINE_GATEWAY')),
    `payment_status`   VARCHAR(20)    NOT NULL DEFAULT 'PENDING'
                       CHECK (`payment_status` IN ('PENDING','PAID','FAILED')),
    `shipping_address` TEXT           NOT NULL,
    `shipping_phone`   VARCHAR(20)    NOT NULL,
    `created_at`       DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`       DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    INDEX `idx_orders_user_id`   (`user_id`),
    INDEX `idx_orders_status`    (`status`),
    INDEX `idx_orders_created_at`(`created_at`),
    CONSTRAINT `fk_orders_user` FOREIGN KEY (`user_id`)
        REFERENCES `users` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
  COMMENT='Đơn hàng của khách hàng';

-- ============================================================
-- TABLE: order_items
-- ============================================================
CREATE TABLE IF NOT EXISTS `order_items` (
    `id`         BIGINT         NOT NULL AUTO_INCREMENT,
    `order_id`   BIGINT         NOT NULL,
    `product_id` BIGINT         NOT NULL,
    `quantity`   INT            NOT NULL CHECK (`quantity` > 0),
    `unit_price` DECIMAL(15, 2) NOT NULL CHECK (`unit_price` >= 0),
    `subtotal`   DECIMAL(15, 2) NOT NULL CHECK (`subtotal` >= 0),
    PRIMARY KEY (`id`),
    INDEX `idx_order_items_order_id`   (`order_id`),
    INDEX `idx_order_items_product_id` (`product_id`),
    CONSTRAINT `fk_order_items_order` FOREIGN KEY (`order_id`)
        REFERENCES `orders` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT `fk_order_items_product` FOREIGN KEY (`product_id`)
        REFERENCES `products` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
  COMMENT='Chi tiết sản phẩm trong từng đơn hàng (snapshot giá)';

-- ============================================================
-- TABLE: payment_transactions
-- ============================================================
CREATE TABLE IF NOT EXISTS `payment_transactions` (
    `id`                    BIGINT         NOT NULL AUTO_INCREMENT,
    `order_id`              BIGINT         NOT NULL,
    `transaction_reference` VARCHAR(100)   NOT NULL COMMENT 'Mã giao dịch từ VNPAY/MoMo',
    `amount`                DECIMAL(15, 2) NOT NULL,
    `status`                VARCHAR(20)    NOT NULL CHECK (`status` IN ('SUCCESS','FAILED')),
    `gateway_response`      JSON           NULL     COMMENT 'Phản hồi đầy đủ từ cổng thanh toán',
    `created_at`            DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_payment_tx_reference` (`transaction_reference`),
    INDEX `idx_payment_tx_order_id`    (`order_id`),
    INDEX `idx_payment_tx_reference`   (`transaction_reference`),
    CONSTRAINT `fk_payment_tx_order` FOREIGN KEY (`order_id`)
        REFERENCES `orders` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
  COMMENT='Lịch sử giao dịch thanh toán điện tử';

-- ============================================================
-- TABLE: audit_logs
-- ============================================================
CREATE TABLE IF NOT EXISTS `audit_logs` (
    `id`           BIGINT       NOT NULL AUTO_INCREMENT,
    `user_id`      BIGINT       NULL     COMMENT 'Người thực hiện hành động',
    `action`       VARCHAR(100) NOT NULL COMMENT 'Loại hành động (CREATE_PRODUCT, GRANT_PERMISSION...)',
    `target_table` VARCHAR(50)  NOT NULL COMMENT 'Bảng chịu tác động',
    `target_id`    BIGINT       NOT NULL COMMENT 'ID record chịu tác động',
    `old_value`    JSON         NULL     COMMENT 'Snapshot dữ liệu cũ',
    `new_value`    JSON         NULL     COMMENT 'Snapshot dữ liệu mới',
    `ip_address`   VARCHAR(45)  NULL     COMMENT 'IP của người thực hiện',
    `created_at`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    INDEX `idx_audit_logs_user_id`    (`user_id`),
    INDEX `idx_audit_logs_action`     (`action`),
    INDEX `idx_audit_logs_created_at` (`created_at`),
    CONSTRAINT `fk_audit_logs_user` FOREIGN KEY (`user_id`)
        REFERENCES `users` (`id`) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
  COMMENT='Nhật ký kiểm toán - ghi lại các thao tác nhạy cảm';

-- ============================================================
-- SEED DATA: Danh mục mặc định
-- ============================================================
INSERT INTO `categories` (`name`, `slug`, `description`) VALUES
('Điện thoại', 'dien-thoai', 'Điện thoại thông minh các thương hiệu hàng đầu'),
('Laptop', 'laptop', 'Máy tính xách tay cho công việc và giải trí');

-- ============================================================
-- SEED DATA: Tài khoản Admin mặc định
-- Password: Admin@123456 (đã băm Bcrypt cost=12)
-- ⚠️ Bắt buộc đổi mật khẩu sau khi deploy lên production
-- ============================================================
INSERT INTO `users` (`email`, `password_hash`, `name`, `phone`, `address`, `role`, `status`) VALUES
('admin@technova.com', '$2a$12$example_bcrypt_hash_here_replace_before_production', 
 'System Admin', '0900000000', 'TechNova HQ, TP.HCM', 'ADMIN', 'ACTIVE');
