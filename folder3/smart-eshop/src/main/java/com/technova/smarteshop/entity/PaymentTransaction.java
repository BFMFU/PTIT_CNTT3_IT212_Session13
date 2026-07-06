package com.technova.smarteshop.entity;

import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Type;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * Entity đại diện cho bảng {@code payment_transactions} - Giao dịch thanh toán.
 *
 * <p>Lưu lịch sử các giao dịch thanh toán trực tuyến (VNPAY, MoMo).
 * Mỗi lần cổng thanh toán callback (IPN Webhook), một record mới được tạo.
 *
 * <p><b>Lý do không extends BaseEntity:</b> Bảng này không cần updated_at
 * vì mỗi giao dịch là bất biến sau khi được tạo (immutable audit record).
 *
 * @author TechNova Development Team
 */
@Entity
@Table(
    name = "payment_transactions",
    indexes = {
        @Index(name = "idx_payment_tx_order_id", columnList = "order_id"),
        @Index(name = "idx_payment_tx_reference", columnList = "transaction_reference")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentTransaction {

    /**
     * Khóa chính tự tăng.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Đơn hàng liên quan đến giao dịch thanh toán.
     *
     * <p><b>Lý do LAZY:</b> Khi xem lịch sử giao dịch, không cần load
     * toàn bộ thông tin đơn hàng.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    /**
     * Mã giao dịch do cổng thanh toán (VNPAY/MoMo) cấp - phải là duy nhất.
     * Dùng để đối soát và tránh xử lý trùng (idempotency).
     */
    @Column(name = "transaction_reference", nullable = false, unique = true, length = 100)
    private String transactionReference;

    /**
     * Số tiền giao dịch thực tế (có thể khác totalAmount của Order trong một số trường hợp).
     */
    @Column(name = "amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    /**
     * Trạng thái giao dịch: SUCCESS hoặc FAILED.
     */
    @Column(name = "status", nullable = false, length = 20)
    private String status;

    /**
     * Phản hồi JSON đầy đủ từ cổng thanh toán để phục vụ đối soát khi có tranh chấp.
     */
    @Type(JsonType.class)
    @Column(name = "gateway_response", columnDefinition = "json")
    private Map<String, Object> gatewayResponse;

    /**
     * Thời điểm giao dịch xảy ra (không dùng BaseEntity vì không cần updatedAt).
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
}
