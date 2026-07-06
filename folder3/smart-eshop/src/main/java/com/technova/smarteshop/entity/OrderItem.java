package com.technova.smarteshop.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

/**
 * Entity đại diện cho bảng {@code order_items} - Chi tiết đơn hàng.
 *
 * <p>Mỗi OrderItem lưu snapshot thông tin của sản phẩm tại thời điểm mua hàng
 * (unit_price, subtotal). Điều này đảm bảo lịch sử đơn hàng không bị thay đổi
 * khi giá sản phẩm thay đổi sau này.
 *
 * <p><b>⚠️ N+1 Risk:</b> Khi load OrderItem và truy cập {@code product.getName()},
 * nếu không JOIN FETCH sẽ trigger thêm query lấy Product.
 * <b>Giải pháp:</b> Dùng subgraph trong @EntityGraph("Order.withItemsAndProducts").
 *
 * @author TechNova Development Team
 */
@Entity
@Table(
    name = "order_items",
    indexes = {
        // idx_order_items_order_id: Tăng tốc query chi tiết đơn hàng
        @Index(name = "idx_order_items_order_id", columnList = "order_id"),
        @Index(name = "idx_order_items_product_id", columnList = "product_id")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderItem {

    /**
     * Khóa chính tự tăng.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Đơn hàng chứa item này.
     *
     * <p><b>Lý do FetchType.LAZY:</b> Khi cần hiển thị thông tin item,
     * không nhất thiết phải load toàn bộ Order.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    /**
     * Sản phẩm trong đơn hàng.
     *
     * <p><b>⚠️ N+1 Risk:</b> Điểm nguy hiểm thứ 2. Khi duyệt list OrderItems
     * để hiển thị tên sản phẩm, cần JOIN FETCH hoặc dùng subgraph.
     *
     * <p><b>Lý do LAZY:</b> Cho phép load OrderItem mà không bắt buộc
     * phải load thông tin sản phẩm (khi chỉ cần quantity và price).
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    /**
     * Số lượng sản phẩm đã mua. Phải > 0.
     */
    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    /**
     * Giá đơn vị tại thời điểm mua hàng (snapshot, không thay đổi khi giá sản phẩm thay đổi).
     */
    @Column(name = "unit_price", nullable = false, precision = 15, scale = 2)
    private BigDecimal unitPrice;

    /**
     * Thành tiền = quantity * unitPrice (tính toán và lưu DB để tối ưu query).
     */
    @Column(name = "subtotal", nullable = false, precision = 15, scale = 2)
    private BigDecimal subtotal;
}
