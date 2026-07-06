package com.technova.smarteshop.service;

import com.technova.smarteshop.dto.common.PagedResponse;
import com.technova.smarteshop.dto.product.CreateProductRequest;
import com.technova.smarteshop.dto.product.ProductResponse;
import com.technova.smarteshop.dto.product.UpdateProductRequest;

/**
 * Service interface định nghĩa các thao tác quản lý sản phẩm.
 *
 * @author TechNova Development Team
 */
public interface ProductService {

    /**
     * Lấy danh sách sản phẩm ACTIVE (public, dùng cho storefront).
     *
     * @param keyword    từ khóa tìm kiếm
     * @param categorySlug slug danh mục
     * @param minPrice   giá tối thiểu
     * @param maxPrice   giá tối đa
     * @param sortBy     cách sắp xếp
     * @param page       trang (bắt đầu từ 1)
     * @param size       số sản phẩm mỗi trang
     * @return PagedResponse chứa danh sách sản phẩm
     */
    PagedResponse<ProductResponse> getActiveProducts(
        String keyword, String categorySlug,
        java.math.BigDecimal minPrice, java.math.BigDecimal maxPrice,
        String sortBy, int page, int size
    );

    /**
     * Xem chi tiết sản phẩm theo slug (public).
     *
     * @param slug slug sản phẩm
     * @return ProductResponse chi tiết sản phẩm
     */
    ProductResponse getProductBySlug(String slug);

    /**
     * Lấy danh sách tất cả sản phẩm cho admin (cả INACTIVE).
     *
     * @param status  trạng thái lọc (null = tất cả)
     * @param keyword từ khóa
     * @param page    trang
     * @param size    kích thước trang
     * @return PagedResponse danh sách sản phẩm
     */
    PagedResponse<ProductResponse> getAllProductsForAdmin(String status, String keyword, int page, int size);

    /**
     * Tạo sản phẩm mới (WAREHOUSE_STAFF, MANAGER).
     *
     * @param request thông tin sản phẩm mới
     * @return ProductResponse sản phẩm vừa tạo
     */
    ProductResponse createProduct(CreateProductRequest request);

    /**
     * Cập nhật sản phẩm (WAREHOUSE_STAFF, MANAGER).
     *
     * @param productId ID sản phẩm
     * @param request   thông tin cập nhật
     * @return ProductResponse sau khi cập nhật
     */
    ProductResponse updateProduct(Long productId, UpdateProductRequest request);

    /**
     * Xóa mềm sản phẩm - đặt status = INACTIVE (WAREHOUSE_STAFF, MANAGER).
     *
     * @param productId ID sản phẩm cần ẩn
     */
    void softDeleteProduct(Long productId);

    /**
     * Lấy danh sách sản phẩm tồn kho thấp (dưới ngưỡng cảnh báo).
     *
     * @param page trang
     * @param size kích thước trang
     * @return PagedResponse danh sách sản phẩm cần nhập thêm
     */
    PagedResponse<ProductResponse> getLowStockProducts(int page, int size);
}
