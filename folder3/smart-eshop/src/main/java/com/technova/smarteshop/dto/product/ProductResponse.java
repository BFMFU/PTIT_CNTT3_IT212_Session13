package com.technova.smarteshop.dto.product;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * DTO response thông tin chi tiết sản phẩm.
 * Dùng cho cả API public (xem chi tiết) và API admin.
 *
 * @author TechNova Development Team
 */
@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ProductResponse {

    /** ID sản phẩm */
    private final Long id;

    /** Tên sản phẩm */
    private final String name;

    /** Slug URL thân thiện */
    private final String slug;

    /** Thương hiệu */
    private final String brand;

    /** Giá bán hiện tại */
    private final BigDecimal price;

    /** Số lượng tồn kho */
    private final Integer stockQuantity;

    /** URL ảnh đại diện */
    private final String imageUrl;

    /** Mô tả sản phẩm */
    private final String description;

    /** Thông số kỹ thuật động (JSON) */
    private final Map<String, Object> attributes;

    /** Trạng thái sản phẩm (ACTIVE/INACTIVE) */
    private final String status;

    /** Tên danh mục */
    private final String category;

    /** ID danh mục */
    private final Long categoryId;

    /** Thời điểm tạo */
    private final LocalDateTime createdAt;

    /** Thời điểm cập nhật gần nhất */
    private final LocalDateTime updatedAt;
}
