package com.technova.smarteshop.controller;

import com.technova.smarteshop.dto.common.ApiResponse;
import com.technova.smarteshop.dto.common.PagedResponse;
import com.technova.smarteshop.dto.product.CreateProductRequest;
import com.technova.smarteshop.dto.product.ProductResponse;
import com.technova.smarteshop.dto.product.UpdateProductRequest;
import com.technova.smarteshop.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Controller Admin - Quản lý sản phẩm (WAREHOUSE_STAFF và MANAGER).
 *
 * <p>Tất cả API trong controller này yêu cầu JWT với role WAREHOUSE_STAFF hoặc MANAGER.
 * Khách hàng (CUSTOMER) truy cập sẽ nhận 403 Forbidden.
 *
 * @author TechNova Development Team
 */
@RestController
@RequestMapping("/api/v1/admin/products")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Admin - Products", description = "Quản lý sản phẩm (WAREHOUSE_STAFF, MANAGER)")
@SecurityRequirement(name = "bearerAuth")
public class AdminProductController {

    private final ProductService productService;

    /**
     * Lấy danh sách tất cả sản phẩm (cả INACTIVE) cho admin.
     *
     * <p>GET /api/v1/admin/products?status=ACTIVE&search=macbook&page=1&limit=20
     *
     * @param status  lọc theo trạng thái (ACTIVE/INACTIVE, null = tất cả)
     * @param search  từ khóa tìm kiếm
     * @param page    số trang
     * @param limit   kích thước trang
     * @return PagedResponse danh sách sản phẩm
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('WAREHOUSE_STAFF', 'MANAGER', 'ADMIN')")
    @Operation(summary = "Danh sách sản phẩm (Admin)", description = "Xem tất cả sản phẩm kể cả INACTIVE")
    public ResponseEntity<PagedResponse<ProductResponse>> getAllProducts(
        @RequestParam(required = false) String status,
        @RequestParam(required = false) String search,
        @RequestParam(defaultValue = "1") int page,
        @RequestParam(defaultValue = "20") int limit
    ) {
        log.debug("GET /api/v1/admin/products - status={}, search={}", status, search);
        return ResponseEntity.ok(productService.getAllProductsForAdmin(status, search, page, limit));
    }

    /**
     * Lấy danh sách sản phẩm tồn kho thấp (dưới ngưỡng cảnh báo).
     *
     * <p>GET /api/v1/admin/products/low-stock
     */
    @GetMapping("/low-stock")
    @PreAuthorize("hasAnyRole('WAREHOUSE_STAFF', 'MANAGER', 'ADMIN')")
    @Operation(summary = "Sản phẩm tồn kho thấp", description = "Danh sách sản phẩm cần nhập thêm hàng")
    public ResponseEntity<PagedResponse<ProductResponse>> getLowStockProducts(
        @RequestParam(defaultValue = "1") int page,
        @RequestParam(defaultValue = "20") int limit
    ) {
        return ResponseEntity.ok(productService.getLowStockProducts(page, limit));
    }

    /**
     * Tạo sản phẩm mới.
     *
     * <p>POST /api/v1/admin/products
     *
     * @param request thông tin sản phẩm mới
     * @return 201 Created với sản phẩm vừa tạo
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('WAREHOUSE_STAFF', 'MANAGER', 'ADMIN')")
    @Operation(summary = "Thêm sản phẩm mới", description = "Tạo sản phẩm mới với thông số kỹ thuật JSON")
    public ResponseEntity<ApiResponse<ProductResponse>> createProduct(
        @Valid @RequestBody CreateProductRequest request
    ) {
        log.info("POST /api/v1/admin/products - name: {}", request.getName());
        ProductResponse created = productService.createProduct(request);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success("Thêm sản phẩm thành công", created));
    }

    /**
     * Cập nhật thông tin sản phẩm.
     *
     * <p>PUT /api/v1/admin/products/{id}
     *
     * @param id      ID sản phẩm cần cập nhật
     * @param request thông tin cập nhật
     * @return 200 OK với sản phẩm sau khi cập nhật
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('WAREHOUSE_STAFF', 'MANAGER', 'ADMIN')")
    @Operation(summary = "Cập nhật sản phẩm", description = "Cập nhật thông tin hoặc thông số kỹ thuật sản phẩm")
    public ResponseEntity<ApiResponse<ProductResponse>> updateProduct(
        @PathVariable Long id,
        @Valid @RequestBody UpdateProductRequest request
    ) {
        log.info("PUT /api/v1/admin/products/{}", id);
        ProductResponse updated = productService.updateProduct(id, request);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật sản phẩm thành công", updated));
    }

    /**
     * Xóa mềm sản phẩm (đặt status = INACTIVE).
     *
     * <p>DELETE /api/v1/admin/products/{id}
     *
     * @param id ID sản phẩm cần ẩn
     * @return 200 OK
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('WAREHOUSE_STAFF', 'MANAGER', 'ADMIN')")
    @Operation(summary = "Ẩn sản phẩm", description = "Soft delete - đặt status INACTIVE, không xóa thật")
    public ResponseEntity<ApiResponse<Void>> deleteProduct(@PathVariable Long id) {
        log.info("DELETE /api/v1/admin/products/{}", id);
        productService.softDeleteProduct(id);
        return ResponseEntity.ok(ApiResponse.success("Sản phẩm đã được ẩn khỏi hệ thống"));
    }
}
