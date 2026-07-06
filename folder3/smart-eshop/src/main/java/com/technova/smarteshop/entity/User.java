package com.technova.smarteshop.entity;

import com.technova.smarteshop.entity.enums.ActiveStatus;
import com.technova.smarteshop.entity.enums.UserRole;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entity đại diện cho bảng {@code users} trong cơ sở dữ liệu.
 *
 * <p>Lưu trữ thông tin tài khoản của tất cả người dùng trong hệ thống:
 * Khách hàng (CUSTOMER), Nhân viên kho (WAREHOUSE_STAFF), Quản lý (MANAGER).
 *
 * <p><b>Lý do FetchType.LAZY cho orders:</b> Tránh tải toàn bộ danh sách đơn hàng
 * mỗi khi load User. Đây là N+1 risk point lớn nhất trong entity này.
 * Khi cần danh sách đơn hàng, sử dụng {@code @EntityGraph} hoặc JOIN FETCH.
 *
 * @author TechNova Development Team
 */
@Entity
@Table(
    name = "users",
    indexes = {
        @Index(name = "idx_users_email", columnList = "email"),
        @Index(name = "idx_users_role_status", columnList = "role, status")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@NamedEntityGraph(
    name = "User.withOrders",
    attributeNodes = @NamedAttributeNode("orders")
)
public class User extends BaseEntity {

    /**
     * Khóa chính tự tăng.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Email đăng nhập - phải là duy nhất trong hệ thống.
     */
    @Column(name = "email", nullable = false, unique = true, length = 150)
    private String email;

    /**
     * Mật khẩu đã được băm bằng Bcrypt (không bao giờ lưu plain text).
     */
    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    /**
     * Họ và tên đầy đủ của người dùng.
     */
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    /**
     * Số điện thoại liên hệ.
     */
    @Column(name = "phone", nullable = false, length = 20)
    private String phone;

    /**
     * Địa chỉ giao hàng mặc định.
     */
    @Column(name = "address", nullable = false, columnDefinition = "TEXT")
    private String address;

    /**
     * Vai trò phân quyền trong hệ thống (RBAC).
     * Liên kết Lazy tới thực thể Role trong DB để tránh N+1.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;

    /**
     * Trạng thái tài khoản - ACTIVE hoặc INACTIVE (bị khóa).
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private ActiveStatus status = ActiveStatus.ACTIVE;

    /**
     * Số lần đăng nhập sai liên tiếp - dùng để chặn Brute Force.
     * Khi đạt ngưỡng 5 lần, khóa tài khoản tạm thời.
     */
    @Column(name = "failed_login_attempts", nullable = false)
    @Builder.Default
    private Integer failedLoginAttempts = 0;

    /**
     * Thời điểm tài khoản bị khóa - null nếu không bị khóa.
     * Tài khoản tự mở khóa sau 15 phút.
     */
    @Column(name = "lock_time")
    private LocalDateTime lockTime;

    /**
     * Danh sách đơn hàng của người dùng.
     *
     * <p><b>⚠️ N+1 Risk:</b> Nếu load danh sách User mà không dùng JOIN FETCH,
     * mỗi User sẽ trigger 1 query riêng để lấy orders.
     * <b>Giải pháp:</b> Dùng @EntityGraph("User.withOrders") khi cần thiết.
     *
     * <p><b>Lý do FetchType.LAZY:</b> Thông thường khi xem thông tin User
     * (profile, đăng nhập...) không cần danh sách đơn hàng.
     * EAGER sẽ luôn load toàn bộ orders gây lãng phí tài nguyên.
     */
    @OneToMany(
        mappedBy = "user",
        fetch = FetchType.LAZY,
        cascade = CascadeType.ALL,
        orphanRemoval = false
    )
    @Builder.Default
    private List<Order> orders = new ArrayList<>();

    /**
     * Danh sách audit logs do user này tạo ra.
     *
     * <p><b>⚠️ N+1 Risk:</b> Tương tự orders, LAZY là bắt buộc.
     */
    @OneToMany(
        mappedBy = "user",
        fetch = FetchType.LAZY,
        cascade = CascadeType.PERSIST
    )
    @Builder.Default
    private List<AuditLog> auditLogs = new ArrayList<>();
}
