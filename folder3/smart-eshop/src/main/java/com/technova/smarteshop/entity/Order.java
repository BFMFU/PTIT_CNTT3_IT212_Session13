package com.technova.smarteshop.entity;

import com.technova.smarteshop.entity.enums.OrderStatus;
import com.technova.smarteshop.entity.enums.PaymentMethod;
import com.technova.smarteshop.entity.enums.PaymentStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.BatchSize;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Entity đại diện cho bảng {@code orders} - Đơn hàng.
 *
 * <p>Một đơn hàng chứa:
 * <ul>
 *   <li>Thông tin người mua (liên kết với User)</li>
 *   <li>Thông tin giao hàng (địa chỉ, SĐT nhận hàng)</li>
 *   <li>Trạng thái đơn hàng và thanh toán</li>
 *   <li>Danh sách sản phẩm đã mua (OrderItems)</li>
 * </ul>
 *
 * <p><b>⚠️ N+1 Risk Points:</b>
 * <ol>
 *   <li>{@code user}: Mỗi order trigger 1 query lấy User nếu không JOIN FETCH.</li>
 *   <li>{@code orderItems}: Khi hiển thị danh sách đơn hàng, mỗi đơn trigger
 *       thêm query lấy items. Dùng {@code @EntityGraph("Order.withItems")} để fix.</li>
 * </ol>
 *
 * @author TechNova Development Team
 */
@Entity
@Table(
    name = "orders",
    indexes = {
        // idx_orders_user_id: Tăng tốc query lịch sử đơn hàng theo user
        @Index(name = "idx_orders_user_id", columnList = "user_id"),
        @Index(name = "idx_orders_status", columnList = "status"),
        @Index(name = "idx_orders_created_at", columnList = "created_at")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@NamedEntityGraph(
    name = "Order.withItems",
    attributeNodes = {
        @NamedAttributeNode("orderItems"),
        @NamedAttributeNode("user")
    }
)
@NamedEntityGraph(
    name = "Order.withItemsAndProducts",
    attributeNodes = {
        @NamedAttributeNode(value = "orderItems", subgraph = "items-subgraph"),
        @NamedAttributeNode("user")
    },
    subgraphs = {
        @NamedSubgraph(
            name = "items-subgraph",
            attributeNodes = @NamedAttributeNode("product")
        )
    }
)
public class Order extends BaseEntity {

    /**
     * Khóa chính tự tăng.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Khách hàng đặt đơn hàng.
     *
     * <p><b>Lý do FetchType.LAZY:</b> Khi Manager xem danh sách đơn hàng,
     * không phải lúc nào cũng cần thông tin đầy đủ của khách hàng.
     * JOIN FETCH chỉ khi cần hiển thị tên khách hàng.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /**
     * Trạng thái đơn hàng hiện tại trong vòng đời.
     * PENDING → PROCESSING → SHIPPED → DELIVERED hoặc CANCELLED.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private OrderStatus status = OrderStatus.PENDING;

    /**
     * Tổng tiền phải thanh toán của đơn hàng. Phải >= 0.
     */
    @Column(name = "total_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal totalAmount;

    /**
     * Phương thức thanh toán: COD hoặc ONLINE_GATEWAY.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", nullable = false, length = 20)
    private PaymentMethod paymentMethod;

    /**
     * Trạng thái thanh toán: PENDING, PAID, hoặc FAILED.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", nullable = false, length = 20)
    @Builder.Default
    private PaymentStatus paymentStatus = PaymentStatus.PENDING;

    /**
     * Địa chỉ giao hàng thực tế (nhập tại thời điểm đặt hàng,
     * có thể khác địa chỉ mặc định của user).
     */
    @Column(name = "shipping_address", nullable = false, columnDefinition = "TEXT")
    private String shippingAddress;

    /**
     * Số điện thoại nhận hàng thực tế.
     */
    @Column(name = "shipping_phone", nullable = false, length = 20)
    private String shippingPhone;

    /**
     * Danh sách chi tiết các sản phẩm trong đơn hàng.
     *
     * <p><b>⚠️ N+1 Risk:</b> Đây là điểm N+1 phổ biến nhất.
     * Khi hiển thị danh sách 20 đơn hàng, nếu không JOIN FETCH,
     * sẽ phát sinh 20 query bổ sung để lấy orderItems của mỗi đơn.
     *
     * <p><b>Giải pháp:</b> Dùng @EntityGraph("Order.withItemsAndProducts")
     * trong OrderRepository khi cần hiển thị chi tiết đơn hàng.
     *
     * <p>{@code orphanRemoval = true}: Khi xóa OrderItem khỏi collection,
     * tự động xóa record trong DB (vì item không có ý nghĩa ngoài đơn hàng).
     *
     * <p>{@code CascadeType.ALL}: Khi tạo/lưu Order, tự động lưu các OrderItem.
     */
    @OneToMany(
        mappedBy = "order",
        fetch = FetchType.LAZY,
        cascade = CascadeType.ALL,
        orphanRemoval = true
    )
    @BatchSize(size = 20)
    @Builder.Default
    private List<OrderItem> orderItems = new ArrayList<>();

    /**
     * Giao dịch thanh toán liên quan đến đơn hàng (nếu thanh toán online).
     *
     * <p><b>Lý do LAZY + Optional:</b> Không phải đơn hàng nào cũng có
     * PaymentTransaction (COD không có). Tránh join không cần thiết.
     */
    @OneToMany(
        mappedBy = "order",
        fetch = FetchType.LAZY,
        cascade = CascadeType.PERSIST
    )
    @Builder.Default
    private List<PaymentTransaction> paymentTransactions = new ArrayList<>();

    // ===== HELPER METHODS =====

    /**
     * Thêm OrderItem vào đơn hàng và thiết lập quan hệ hai chiều.
     *
     * @param item OrderItem cần thêm vào đơn hàng
     */
    public void addOrderItem(OrderItem item) {
        orderItems.add(item);
        item.setOrder(this);
    }

    /**
     * Kiểm tra đơn hàng có thể hủy không.
     * Chỉ cho phép hủy khi đơn hàng ở trạng thái PENDING.
     *
     * @return true nếu có thể hủy
     */
    public boolean isCancellable() {
        return OrderStatus.PENDING.equals(this.status);
    }
}
