package com.technova.smarteshop.dto.product;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Map;

/**
 * DTO cho request cập nhật sản phẩm ({@code PUT /api/v1/admin/products/:id}).
 * Tất cả field là optional - chỉ cập nhật field nào được cung cấp.
 *
 * @author TechNova Development Team
 */
@Getter
@Setter
public class UpdateProductRequest {

    /**
     * ID danh mục mới (null = không thay đổi).
     */
    private Long categoryId;

    /**
     * Tên sản phẩm mới (null = không thay đổi).
     */
    @Size(max = 255, message = "Tên sản phẩm tối đa 255 ký tự")
    private String name;

    /**
     * Thương hiệu mới (null = không thay đổi).
     */
    @Size(max = 50, message = "Thương hiệu tối đa 50 ký tự")
    private String brand;

    /**
     * Giá bán mới (null = không thay đổi).
     */
    @DecimalMin(value = "0.0", message = "Giá sản phẩm phải >= 0")
    private BigDecimal price;

    /**
     * Số lượng tồn kho mới (null = không thay đổi).
     */
    @Min(value = 0, message = "Số lượng tồn kho phải >= 0")
    private Integer stockQuantity;

    /**
     * URL ảnh mới (null = không thay đổi).
     */
    @Size(max = 500, message = "URL ảnh tối đa 500 ký tự")
    private String imageUrl;

    /**
     * Thông số kỹ thuật mới (null = không thay đổi, {} = xóa tất cả attributes).
     */
    private Map<String, Object> attributes;

    /**
     * Mô tả mới (null = không thay đổi).
     */
    private String description;
}
