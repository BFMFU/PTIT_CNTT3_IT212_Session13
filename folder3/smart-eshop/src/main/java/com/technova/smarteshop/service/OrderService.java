package com.technova.smarteshop.service;

import com.technova.smarteshop.dto.common.PagedResponse;
import com.technova.smarteshop.dto.order.CreateOrderRequest;
import com.technova.smarteshop.dto.order.OrderResponse;
import com.technova.smarteshop.entity.enums.OrderStatus;

/**
 * Service interface định nghĩa các thao tác quản lý đơn hàng.
 *
 * @author TechNova Development Team
 */
public interface OrderService {

    /**
     * Khách hàng đặt hàng mới từ giỏ hàng.
     * Áp dụng Pessimistic Lock để tránh over-selling.
     *
     * @param request    thông tin đơn hàng
     * @param customerId ID khách hàng đang đặt
     * @return OrderResponse với paymentUrl nếu thanh toán online
     */
    OrderResponse createOrder(CreateOrderRequest request, Long customerId);

    /**
     * Khách hàng xem lịch sử đơn hàng của mình.
     *
     * @param customerId ID khách hàng
     * @param status     lọc theo trạng thái (null = tất cả)
     * @param page       trang
     * @param size       kích thước trang
     * @return PagedResponse danh sách đơn hàng
     */
    PagedResponse<OrderResponse> getCustomerOrders(Long customerId, String status, int page, int size);

    /**
     * Lấy chi tiết đơn hàng theo ID (kiểm tra ownership).
     *
     * @param orderId    ID đơn hàng
     * @param customerId ID khách hàng (để verify ownership)
     * @return OrderResponse chi tiết đơn hàng
     */
    OrderResponse getOrderById(Long orderId, Long customerId);

    /**
     * Khách hàng tự hủy đơn hàng (chỉ khi PENDING).
     *
     * @param orderId    ID đơn hàng
     * @param customerId ID khách hàng
     */
    void cancelOrder(Long orderId, Long customerId);

    /**
     * Admin xem tất cả đơn hàng trong hệ thống.
     *
     * @param status    lọc theo trạng thái
     * @param startDate ngày bắt đầu
     * @param endDate   ngày kết thúc
     * @param page      trang
     * @param size      kích thước trang
     * @return PagedResponse danh sách đơn hàng
     */
    PagedResponse<OrderResponse> getAllOrdersForAdmin(
        String status, String startDate, String endDate, int page, int size
    );

    /**
     * Admin cập nhật trạng thái vận chuyển đơn hàng.
     *
     * @param orderId   ID đơn hàng
     * @param newStatus trạng thái mới
     */
    void updateOrderStatus(Long orderId, String newStatus);

    /**
     * Xử lý kết quả thanh toán từ Payment Gateway (IPN Webhook).
     *
     * @param orderId              ID đơn hàng
     * @param transactionReference mã giao dịch từ cổng thanh toán
     * @param amount               số tiền giao dịch
     * @param isSuccess            kết quả giao dịch
     * @param gatewayResponse      JSON response đầy đủ từ cổng
     */
    void processPaymentCallback(
        Long orderId, String transactionReference,
        java.math.BigDecimal amount, boolean isSuccess,
        java.util.Map<String, Object> gatewayResponse
    );
}
