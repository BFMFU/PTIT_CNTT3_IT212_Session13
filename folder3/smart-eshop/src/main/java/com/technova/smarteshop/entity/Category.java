package com.technova.smarteshop.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Entity đại diện cho bảng {@code categories} - Danh mục sản phẩm.
 *
 * <p>Ví dụ danh mục: "Điện thoại", "Laptop".
 *
 * <p><b>Lý do FetchType.LAZY cho products:</b> Khi hiển thị danh sách danh mục
 * (menu navigation), không cần load toàn bộ sản phẩm trong từng danh mục.
 * Sẽ gây N+1 nghiêm trọng nếu dùng EAGER khi có hàng nghìn sản phẩm.
 *
 * @author TechNova Development Team
 */
@Entity
@Table(
    name = "categories",
    indexes = {
        @Index(name = "idx_categories_slug", columnList = "slug")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Category extends BaseEntity {

    /**
     * Khóa chính tự tăng.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Tên danh mục (ví dụ: Điện thoại, Laptop).
     */
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    /**
     * Slug URL thân thiện - định danh duy nhất (ví dụ: "dien-thoai", "laptop").
     */
    @Column(name = "slug", nullable = false, unique = true, length = 120)
    private String slug;

    /**
     * Mô tả chi tiết về danh mục.
     */
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    /**
     * Danh sách sản phẩm thuộc danh mục này.
     *
     * <p><b>⚠️ N+1 Risk:</b> Không nên load khi liệt kê danh sách Category.
     * Dùng JOIN FETCH chỉ khi cần thiết.
     *
     * <p><b>Lý do LAZY:</b> Tránh load hàng nghìn sản phẩm chỉ vì cần danh sách
     * các danh mục để hiển thị menu.
     */
    @OneToMany(
        mappedBy = "category",
        fetch = FetchType.LAZY,
        cascade = CascadeType.PERSIST,
        orphanRemoval = false
    )
    @Builder.Default
    private List<Product> products = new ArrayList<>();
}
