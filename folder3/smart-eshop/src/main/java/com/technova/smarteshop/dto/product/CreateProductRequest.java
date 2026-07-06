package com.technova.smarteshop.dto.product;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Map;

/**
 * DTO cho request tạo sản phẩm mới ({@code POST /api/v1/admin/products}).
 * Chỉ dành cho WAREHOUSE_STAFF và MANAGER.
 *
 * @author TechNova Development Team
 */
@Getter
@Setter
public class CreateProductRequest {

    /**
     * ID danh mục sản phẩm - phải tồn tại trong DB.
     */
    @NotNull(message = "Danh mục sản phẩm không được để trống")
    private Long categoryId;

    /**
     * Tên sản phẩm.
     */
    @NotBlank(message = "Tên sản phẩm không được để trống")
    @Size(max = 255, message = "Tên sản phẩm tối đa 255 ký tự")
    private String name;

    /**
     * Slug URL thân thiện - nếu không cung cấp sẽ tự động tạo từ name.
     */
    @Size(max = 255, message = "Slug tối đa 255 ký tự")
    private String slug;

    /**
     * Thương hiệu sản phẩm (Apple, Samsung, Dell...).
     */
    @NotBlank(message = "Thương hiệu không được để trống")
    @Size(max = 50, message = "Thương hiệu tối đa 50 ký tự")
    private String brand;

    /**
     * Giá bán sản phẩm - phải >= 0.
     */
    @NotNull(message = "Giá sản phẩm không được để trống")
    @DecimalMin(value = "0.0", message = "Giá sản phẩm phải >= 0")
    private BigDecimal price;

    /**
     * Số lượng tồn kho ban đầu - phải >= 0.
     */
    @NotNull(message = "Số lượng tồn kho không được để trống")
    @Min(value = 0, message = "Số lượng tồn kho phải >= 0")
    private Integer stockQuantity;

    /**
     * URL ảnh đại diện sản phẩm.
     */
    @Size(max = 500, message = "URL ảnh tối đa 500 ký tự")
    private String imageUrl;

    /**
     * Thông số kỹ thuật động (JSON).
     * Ví dụ: {"cpu": "Intel i9", "ram": "16GB"}
     */
    private Map<String, Object> attributes;

    /**
     * Mô tả chi tiết sản phẩm.
     */
    private String description;
}
