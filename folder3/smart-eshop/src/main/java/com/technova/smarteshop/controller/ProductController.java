package com.technova.smarteshop.controller;

import com.technova.smarteshop.dto.common.ApiResponse;
import com.technova.smarteshop.dto.common.PagedResponse;
import com.technova.smarteshop.dto.product.ProductResponse;
import com.technova.smarteshop.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

/**
 * Controller xử lý API sản phẩm public (không cần xác thực).
 *
 * <p>Phục vụ Storefront - khách vãng lai và khách hàng xem sản phẩm.
 *
 * @author TechNova Development Team
 */
@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Products - Public", description = "API sản phẩm công khai (không cần đăng nhập)")
public class ProductController {

    private final ProductService productService;

    /**
     * Lấy danh sách sản phẩm ACTIVE với tìm kiếm và lọc.
     *
     * <p>GET /api/v1/products?page=1&limit=20&search=iphone&category=dien-thoai&minPrice=10000000
     *
     * @param search       từ khóa tìm kiếm
     * @param category     slug danh mục
     * @param minPrice     giá tối thiểu
     * @param maxPrice     giá tối đa
     * @param sortBy       cách sắp xếp (price_asc, price_desc, newest)
     * @param page         số trang (bắt đầu từ 1)
     * @param limit        số sản phẩm mỗi trang
     * @return PagedResponse danh sách sản phẩm
     */
    @GetMapping
    @Operation(summary = "Danh sách sản phẩm", description = "Xem sản phẩm với phân trang, tìm kiếm và lọc")
    public ResponseEntity<PagedResponse<ProductResponse>> getProducts(
        @RequestParam(required = false) String search,
        @RequestParam(required = false) String category,
        @RequestParam(required = false) BigDecimal minPrice,
        @RequestParam(required = false) BigDecimal maxPrice,
        @RequestParam(defaultValue = "newest") String sortBy,
        @RequestParam(defaultValue = "1") int page,
        @RequestParam(defaultValue = "20") int limit
    ) {
        log.debug("GET /api/v1/products - search={}, category={}, page={}", search, category, page);
        PagedResponse<ProductResponse> response = productService.getActiveProducts(
            search, category, minPrice, maxPrice, sortBy, page, limit
        );
        return ResponseEntity.ok(response);
    }

    /**
     * Xem chi tiết sản phẩm theo slug.
     *
     * <p>GET /api/v1/products/{slug}
     *
     * @param slug slug sản phẩm (ví dụ: "iphone-15-pro-max-256gb")
     * @return ProductResponse chi tiết đầy đủ
     */
    @GetMapping("/{slug}")
    @Operation(summary = "Chi tiết sản phẩm", description = "Xem đầy đủ thông tin và thông số kỹ thuật sản phẩm")
    public ResponseEntity<ApiResponse<ProductResponse>> getProductBySlug(@PathVariable String slug) {
        log.debug("GET /api/v1/products/{}", slug);
        ProductResponse product = productService.getProductBySlug(slug);
        return ResponseEntity.ok(ApiResponse.success(product));
    }
}
