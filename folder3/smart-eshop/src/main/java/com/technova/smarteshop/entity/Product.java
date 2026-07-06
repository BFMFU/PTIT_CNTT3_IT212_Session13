package com.technova.smarteshop.entity;

import com.technova.smarteshop.entity.enums.ActiveStatus;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.Type;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Entity đại diện cho bảng {@code products} - Sản phẩm điện tử.
 *
 * <p>Hỗ trợ lưu thông số kỹ thuật động dưới dạng JSON (attributes)
 * để linh hoạt với các loại sản phẩm khác nhau (Laptop, Điện thoại...).
 *
 * <p><b>⚠️ N+1 Risk Points:</b>
 * <ol>
 *   <li>Quan hệ {@code category}: Khi load danh sách sản phẩm, mỗi sản phẩm
 *       sẽ query thêm 1 lần để lấy Category nếu dùng EAGER.</li>
 *   <li>Quan hệ {@code orderItems}: Khi load sản phẩm để xem lịch sử bán hàng,
 *       sẽ trigger query lấy toàn bộ order_items.</li>
 * </ol>
 *
 * <p><b>Giải pháp:</b> Sử dụng {@code @EntityGraph} với attributeNode "category"
 * khi API cần thông tin danh mục. Sử dụng JOIN FETCH trong JPQL cho report.
 *
 * @author TechNova Development Team
 */
@Entity
@Table(
    name = "products",
    indexes = {
        // idx_products_slug: Tăng tốc query theo URL slug
        @Index(name = "idx_products_slug", columnList = "slug"),
        // idx_products_category_price: Tối ưu filter theo danh mục + khoảng giá
        @Index(name = "idx_products_category_price", columnList = "category_id, price"),
        // idx_products_status: Tối ưu query sản phẩm ACTIVE
        @Index(name = "idx_products_status", columnList = "status"),
        // idx_products_brand: Tối ưu filter theo thương hiệu
        @Index(name = "idx_products_brand", columnList = "brand")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@NamedEntityGraph(
    name = "Product.withCategory",
    attributeNodes = @NamedAttributeNode("category")
)
public class Product extends BaseEntity {

    /**
     * Khóa chính tự tăng.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Danh mục sản phẩm (Laptop/Điện thoại).
     *
     * <p><b>Lý do FetchType.LAZY:</b> Khi hiển thị danh sách sản phẩm,
     * có thể không cần chi tiết category. LAZY cho phép quyết định khi nào
     * cần join. Dùng @EntityGraph("Product.withCategory") khi cần.
     *
     * <p><b>⚠️ N+1 Risk:</b> Nếu duyệt List<Product> và gọi product.getCategory().getName()
     * mà không dùng JOIN FETCH, sẽ phát sinh N query cho N sản phẩm.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    /**
     * Tên sản phẩm (ví dụ: "iPhone 15 Pro Max 256GB").
     */
    @Column(name = "name", nullable = false, length = 255)
    private String name;

    /**
     * Slug URL thân thiện - phải là duy nhất (ví dụ: "iphone-15-pro-max-256gb").
     */
    @Column(name = "slug", nullable = false, unique = true, length = 255)
    private String slug;

    /**
     * Thương hiệu sản phẩm (Apple, Samsung, Dell, Asus...).
     */
    @Column(name = "brand", nullable = false, length = 50)
    private String brand;

    /**
     * Giá bán hiện tại của sản phẩm. Phải >= 0.
     */
    @Column(name = "price", nullable = false, precision = 15, scale = 2)
    private BigDecimal price;

    /**
     * Số lượng tồn kho vật lý hiện tại. Phải >= 0.
     * Giảm khi đặt hàng thành công, tăng khi nhập thêm hàng.
     */
    @Column(name = "stock_quantity", nullable = false)
    @Builder.Default
    private Integer stockQuantity = 0;

    /**
     * Thông số kỹ thuật động dưới dạng JSON.
     * Ví dụ Laptop: {"cpu": "Intel i9", "ram": "16GB", "storage": "512GB SSD"}
     * Ví dụ Điện thoại: {"screen": "6.7 inch", "camera": "108MP", "battery": "5000mAh"}
     */
    @Type(JsonType.class)
    @Column(name = "attributes", columnDefinition = "json")
    private Map<String, Object> attributes;

    /**
     * Mô tả chi tiết sản phẩm (HTML hoặc plain text).
     */
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    /**
     * URL ảnh đại diện sản phẩm.
     */
    @Column(name = "image_url", length = 500)
    private String imageUrl;

    /**
     * Trạng thái sản phẩm - ACTIVE (hiển thị) hoặc INACTIVE (soft delete, ẩn).
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private ActiveStatus status = ActiveStatus.ACTIVE;

    /**
     * Danh sách chi tiết đơn hàng có chứa sản phẩm này.
     *
     * <p><b>⚠️ N+1 Risk:</b> Không bao giờ truy cập collection này khi đang
     * duyệt danh sách sản phẩm. Chỉ dùng trong report queries với JOIN FETCH.
     *
     * <p>{@code @BatchSize(size = 20)}: Khi cần load batch nhiều collections cùng lúc,
     * Hibernate sẽ gộp thành các batch query thay vì N query riêng lẻ.
     */
    @OneToMany(
        mappedBy = "product",
        fetch = FetchType.LAZY,
        cascade = CascadeType.PERSIST
    )
    @BatchSize(size = 20)
    @Builder.Default
    private List<OrderItem> orderItems = new ArrayList<>();
}
