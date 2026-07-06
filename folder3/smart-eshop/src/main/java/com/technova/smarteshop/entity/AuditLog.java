package com.technova.smarteshop.entity;

import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Type;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Entity đại diện cho bảng {@code audit_logs} - Nhật ký kiểm toán.
 *
 * <p>Ghi nhận mọi hành động nhạy cảm của nhân viên và quản lý để phục vụ
 * công tác kiểm toán khi có tranh chấp hoặc sự cố.
 *
 * <p><b>Đối tượng ghi log bắt buộc:</b>
 * <ul>
 *   <li>Manager thay đổi quyền hạn nhân viên</li>
 *   <li>Nhân viên kho thêm/sửa/xóa sản phẩm</li>
 *   <li>Nhân viên kho điều chỉnh tồn kho</li>
 *   <li>Hệ thống hủy đơn hàng do lỗi thanh toán</li>
 * </ul>
 *
 * <p><b>Lý do không extends BaseEntity:</b> Audit log là immutable (bất biến),
 * không được phép update sau khi tạo. Không cần updated_at.
 *
 * @author TechNova Development Team
 */
@Entity
@Table(
    name = "audit_logs",
    indexes = {
        @Index(name = "idx_audit_logs_user_id", columnList = "user_id"),
        @Index(name = "idx_audit_logs_action", columnList = "action"),
        @Index(name = "idx_audit_logs_created_at", columnList = "created_at")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLog {

    /**
     * Khóa chính (BIGINT để chứa khối lượng log lớn trong dài hạn).
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Nhân viên/Manager thực hiện hành động.
     *
     * <p><b>Lý do LAZY:</b> Khi xem audit log thường chỉ cần userId,
     * không cần load toàn bộ User entity.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    /**
     * Loại hành động (ví dụ: "CREATE_PRODUCT", "GRANT_PERMISSION", "UPDATE_STOCK").
     */
    @Column(name = "action", nullable = false, length = 100)
    private String action;

    /**
     * Tên bảng chịu tác động (ví dụ: "products", "users").
     */
    @Column(name = "target_table", nullable = false, length = 50)
    private String targetTable;

    /**
     * Khóa chính của record bị tác động.
     */
    @Column(name = "target_id", nullable = false)
    private Long targetId;

    /**
     * Dữ liệu cũ trước khi thay đổi (JSON snapshot).
     * null nếu là hành động CREATE.
     */
    @Type(JsonType.class)
    @Column(name = "old_value", columnDefinition = "json")
    private Map<String, Object> oldValue;

    /**
     * Dữ liệu mới sau khi thay đổi (JSON snapshot).
     * null nếu là hành động DELETE.
     */
    @Type(JsonType.class)
    @Column(name = "new_value", columnDefinition = "json")
    private Map<String, Object> newValue;

    /**
     * Địa chỉ IP của client thực hiện hành động.
     */
    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    /**
     * Thời điểm thực hiện hành động - bất biến sau khi tạo.
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
}
