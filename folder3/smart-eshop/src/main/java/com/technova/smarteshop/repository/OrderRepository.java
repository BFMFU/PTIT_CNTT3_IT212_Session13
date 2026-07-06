package com.technova.smarteshop.repository;

import com.technova.smarteshop.entity.Order;
import com.technova.smarteshop.entity.enums.OrderStatus;
import com.technova.smarteshop.entity.enums.PaymentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository quản lý truy vấn dữ liệu cho {@link Order}.
 *
 * <p><b>N+1 Prevention Strategy:</b>
 * <ul>
 *   <li>Dùng {@code @EntityGraph("Order.withItems")} khi cần load items</li>
 *   <li>Dùng {@code @EntityGraph("Order.withItemsAndProducts")} khi cần load cả product trong item</li>
 *   <li>Tránh gọi getOrderItems() từ loop mà không JOIN FETCH trước</li>
 * </ul>
 *
 * @author TechNova Development Team
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    /**
     * Lấy lịch sử đơn hàng của khách hàng với phân trang.
     * JOIN FETCH user để tránh N+1.
     *
     * @param userId   ID của khách hàng
     * @param pageable phân trang
     * @return Page đơn hàng của khách hàng
     */
    @EntityGraph(value = "Order.withItems")
    @Query("SELECT o FROM Order o WHERE o.user.id = :userId ORDER BY o.createdAt DESC")
    Page<Order> findByUserIdOrderByCreatedAtDesc(@Param("userId") Long userId, Pageable pageable);

    /**
     * Lấy đơn hàng chi tiết theo ID, đồng thời JOIN FETCH items và products.
     *
     * <p><b>⚠️ N+1 đã được giải quyết:</b> EntityGraph "Order.withItemsAndProducts"
     * sẽ tạo một SQL JOIN FETCH để load Order + OrderItems + Products trong 1 query.
     *
     * @param orderId ID đơn hàng
     * @return Optional chứa Order với đầy đủ items và products
     */
    @EntityGraph(value = "Order.withItemsAndProducts")
    Optional<Order> findById(Long orderId);

    /**
     * Lấy đơn hàng theo ID và userId - dùng để kiểm tra ownership (khách hàng chỉ xem đơn của mình).
     *
     * @param orderId ID đơn hàng
     * @param userId  ID khách hàng
     * @return Optional chứa Order nếu đơn thuộc về userId
     */
    @EntityGraph(value = "Order.withItemsAndProducts")
    Optional<Order> findByIdAndUserId(Long orderId, Long userId);

    /**
     * Lấy tất cả đơn hàng cho admin với filter theo status và khoảng ngày.
     *
     * @param status    trạng thái đơn hàng (nullable = lấy tất cả)
     * @param startDate ngày bắt đầu (nullable)
     * @param endDate   ngày kết thúc (nullable)
     * @param pageable  phân trang
     * @return Page đơn hàng
     */
    @EntityGraph(attributePaths = {"user"})
    @Query("""
        SELECT o FROM Order o
        WHERE (:status IS NULL OR o.status = :status)
          AND (:startDate IS NULL OR o.createdAt >= :startDate)
          AND (:endDate IS NULL OR o.createdAt <= :endDate)
        ORDER BY o.createdAt DESC
        """)
    Page<Order> findAllForAdmin(
        @Param("status") OrderStatus status,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate,
        Pageable pageable
    );

    /**
     * Tính tổng doanh thu theo khoảng thời gian (chỉ tính đơn DELIVERED hoặc PROCESSING).
     * Dùng cho báo cáo Manager.
     *
     * @param startDate ngày bắt đầu khoảng thời gian
     * @param endDate   ngày kết thúc khoảng thời gian
     * @return Tổng doanh thu, hoặc 0 nếu không có đơn
     */
    @Query("""
        SELECT COALESCE(SUM(o.totalAmount), 0)
        FROM Order o
        WHERE o.createdAt BETWEEN :startDate AND :endDate
          AND o.status IN ('DELIVERED', 'PROCESSING', 'SHIPPED')
          AND o.paymentStatus = 'PAID'
        """)
    BigDecimal calculateRevenue(
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );

    /**
     * Đếm số đơn hàng theo trạng thái trong khoảng thời gian.
     *
     * @param status    trạng thái đơn hàng
     * @param startDate ngày bắt đầu
     * @param endDate   ngày kết thúc
     * @return Số lượng đơn hàng
     */
    @Query("""
        SELECT COUNT(o) FROM Order o
        WHERE o.status = :status
          AND o.createdAt BETWEEN :startDate AND :endDate
        """)
    Long countByStatusAndDateRange(
        @Param("status") OrderStatus status,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );

    /**
     * Lấy dữ liệu doanh thu theo từng ngày trong khoảng thời gian.
     * Dùng để vẽ Line Chart cho báo cáo doanh thu.
     *
     * @param startDate ngày bắt đầu
     * @param endDate   ngày kết thúc
     * @return List Object[] [date, revenue]
     */
    @Query("""
        SELECT DATE(o.createdAt), COALESCE(SUM(o.totalAmount), 0)
        FROM Order o
        WHERE o.createdAt BETWEEN :startDate AND :endDate
          AND o.status IN ('DELIVERED', 'PROCESSING', 'SHIPPED')
          AND o.paymentStatus = 'PAID'
        GROUP BY DATE(o.createdAt)
        ORDER BY DATE(o.createdAt)
        """)
    List<Object[]> getRevenueByDay(
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );

    /**
     * Tìm đơn hàng theo trạng thái thanh toán.
     * Dùng cho Payment Webhook để xử lý kết quả giao dịch.
     *
     * @param orderId       ID đơn hàng
     * @param paymentStatus trạng thái thanh toán
     * @return Optional chứa Order
     */
    Optional<Order> findByIdAndPaymentStatus(Long orderId, PaymentStatus paymentStatus);
}
