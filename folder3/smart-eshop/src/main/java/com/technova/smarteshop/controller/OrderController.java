package com.technova.smarteshop.controller;

import com.technova.smarteshop.dto.common.ApiResponse;
import com.technova.smarteshop.dto.common.PagedResponse;
import com.technova.smarteshop.dto.order.CreateOrderRequest;
import com.technova.smarteshop.dto.order.OrderResponse;
import com.technova.smarteshop.service.OrderService;
import com.technova.smarteshop.util.SecurityUtil;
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
 * Controller xử lý các API đơn hàng cho khách hàng.
 *
 * @author TechNova Development Team
 */
@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Orders - Customer", description = "Đặt hàng và xem lịch sử đơn hàng (CUSTOMER)")
@SecurityRequirement(name = "bearerAuth")
public class OrderController {

    private final OrderService orderService;

    /**
     * Khách hàng đặt hàng mới.
     *
     * <p>POST /api/v1/orders
     *
     * @param request thông tin đơn hàng (địa chỉ, SĐT, phương thức thanh toán, items)
     * @return 201 Created với thông tin đơn hàng và paymentUrl nếu online
     */
    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "Đặt hàng", description = "Tạo đơn hàng mới từ giỏ hàng với Pessimistic Lock tránh over-selling")
    public ResponseEntity<ApiResponse<OrderResponse>> createOrder(
        @Valid @RequestBody CreateOrderRequest request
    ) {
        // Lấy ID khách hàng đang đăng nhập từ SecurityContext
        Long customerId = SecurityUtil.getCurrentUserId();
        log.info("POST /api/v1/orders - customerId={}, paymentMethod={}",
            customerId, request.getPaymentMethod());

        OrderResponse order = orderService.createOrder(request, customerId);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success("Đơn hàng đã được tạo thành công", order));
    }

    /**
     * Xem lịch sử đơn hàng của chính khách hàng.
     *
     * <p>GET /api/v1/orders?page=1&limit=10&status=DELIVERED
     *
     * @param status lọc theo trạng thái
     * @param page   trang
     * @param limit  kích thước trang
     * @return PagedResponse danh sách đơn hàng từ mới đến cũ
     */
    @GetMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "Lịch sử đơn hàng", description = "Xem tất cả đơn hàng của tài khoản đang đăng nhập")
    public ResponseEntity<PagedResponse<OrderResponse>> getMyOrders(
        @RequestParam(required = false) String status,
        @RequestParam(defaultValue = "1") int page,
        @RequestParam(defaultValue = "10") int limit
    ) {
        Long customerId = SecurityUtil.getCurrentUserId();
        return ResponseEntity.ok(orderService.getCustomerOrders(customerId, status, page, limit));
    }

    /**
     * Xem chi tiết một đơn hàng cụ thể (chỉ đơn của chính mình).
     *
     * <p>GET /api/v1/orders/{id}
     *
     * @param id ID đơn hàng
     * @return OrderResponse chi tiết đơn hàng
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "Chi tiết đơn hàng", description = "Xem chi tiết đơn hàng (chỉ đơn của chính mình)")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrderById(@PathVariable Long id) {
        Long customerId = SecurityUtil.getCurrentUserId();
        OrderResponse order = orderService.getOrderById(id, customerId);
        return ResponseEntity.ok(ApiResponse.success(order));
    }

    /**
     * Khách hàng hủy đơn hàng (chỉ khi đơn ở trạng thái PENDING).
     *
     * <p>DELETE /api/v1/orders/{id}
     *
     * @param id ID đơn hàng cần hủy
     * @return 200 OK
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "Hủy đơn hàng", description = "Chỉ hủy được khi đơn ở trạng thái PENDING")
    public ResponseEntity<ApiResponse<Void>> cancelOrder(@PathVariable Long id) {
        Long customerId = SecurityUtil.getCurrentUserId();
        log.info("DELETE /api/v1/orders/{} - customerId={}", id, customerId);
        orderService.cancelOrder(id, customerId);
        return ResponseEntity.ok(ApiResponse.success("Đơn hàng đã được hủy thành công"));
    }
}
