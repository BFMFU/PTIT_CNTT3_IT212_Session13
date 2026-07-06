package com.technova.smarteshop.controller;

import com.technova.smarteshop.dto.common.ApiResponse;
import com.technova.smarteshop.dto.common.PagedResponse;
import com.technova.smarteshop.dto.order.OrderResponse;
import com.technova.smarteshop.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Controller Admin - Quản lý đơn hàng (WAREHOUSE_STAFF và MANAGER).
 *
 * @author TechNova Development Team
 */
@RestController
@RequestMapping("/api/v1/admin/orders")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Admin - Orders", description = "Quản lý đơn hàng toàn hệ thống (WAREHOUSE_STAFF, MANAGER)")
@SecurityRequirement(name = "bearerAuth")
public class AdminOrderController {

    private final OrderService orderService;

    /**
     * Lấy tất cả đơn hàng trong hệ thống với filter.
     *
     * <p>GET /api/v1/admin/orders?status=PROCESSING&startDate=2026-07-01&page=1
     *
     * @param status    lọc theo trạng thái
     * @param startDate ngày bắt đầu (yyyy-MM-dd)
     * @param endDate   ngày kết thúc (yyyy-MM-dd)
     * @param page      trang
     * @param limit     kích thước trang
     * @return PagedResponse danh sách đơn hàng
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('WAREHOUSE_STAFF', 'MANAGER', 'ADMIN')")
    @Operation(summary = "Danh sách đơn hàng (Admin)", description = "Xem tất cả đơn hàng của hệ thống với filter")
    public ResponseEntity<PagedResponse<OrderResponse>> getAllOrders(
        @RequestParam(required = false) String status,
        @RequestParam(required = false) String startDate,
        @RequestParam(required = false) String endDate,
        @RequestParam(defaultValue = "1") int page,
        @RequestParam(defaultValue = "20") int limit
    ) {
        log.debug("GET /api/v1/admin/orders - status={}, startDate={}", status, startDate);
        return ResponseEntity.ok(
            orderService.getAllOrdersForAdmin(status, startDate, endDate, page, limit)
        );
    }

    /**
     * Cập nhật trạng thái vận chuyển đơn hàng.
     *
     * <p>PUT /api/v1/admin/orders/{id}/status
     * Luồng: PROCESSING → SHIPPED → DELIVERED
     *
     * @param id   ID đơn hàng
     * @param body JSON body chứa trạng thái mới: {"status": "SHIPPED"}
     * @return 200 OK
     */
    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('WAREHOUSE_STAFF', 'MANAGER', 'ADMIN')")
    @Operation(summary = "Cập nhật trạng thái đơn", description = "Chuyển trạng thái: PROCESSING → SHIPPED → DELIVERED")
    public ResponseEntity<ApiResponse<Void>> updateOrderStatus(
        @PathVariable Long id,
        @RequestBody Map<String, String> body
    ) {
        String newStatus = body.get("status");
        if (newStatus == null || newStatus.isBlank()) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("Trạng thái mới không được để trống"));
        }
        log.info("PUT /api/v1/admin/orders/{}/status - newStatus={}", id, newStatus);
        orderService.updateOrderStatus(id, newStatus);
        return ResponseEntity.ok(
            ApiResponse.success("Trạng thái đơn hàng đã được cập nhật thành " + newStatus)
        );
    }
}
