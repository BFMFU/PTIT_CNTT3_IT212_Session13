package com.technova.smarteshop.service.impl;

import com.technova.smarteshop.dto.common.PagedResponse;
import com.technova.smarteshop.dto.order.CreateOrderRequest;
import com.technova.smarteshop.dto.order.OrderResponse;
import com.technova.smarteshop.entity.*;
import com.technova.smarteshop.entity.enums.OrderStatus;
import com.technova.smarteshop.entity.enums.PaymentMethod;
import com.technova.smarteshop.entity.enums.PaymentStatus;
import com.technova.smarteshop.exception.BadRequestException;
import com.technova.smarteshop.exception.ForbiddenException;
import com.technova.smarteshop.exception.InsufficientStockException;
import com.technova.smarteshop.exception.ResourceNotFoundException;
import com.technova.smarteshop.mapper.OrderMapper;
import com.technova.smarteshop.repository.OrderRepository;
import com.technova.smarteshop.repository.PaymentTransactionRepository;
import com.technova.smarteshop.repository.ProductRepository;
import com.technova.smarteshop.repository.UserRepository;
import com.technova.smarteshop.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Implementation của {@link OrderService}.
 *
 * <p><b>Điểm quan trọng về Transaction:</b>
 * Toàn bộ quy trình tạo đơn hàng (kiểm tra tồn kho → trừ tồn kho → tạo order)
 * nằm trong 1 Transaction. Nếu bất kỳ bước nào thất bại, toàn bộ rollback.
 * Dùng Pessimistic Lock để tránh over-selling khi nhiều user đặt cùng lúc.
 *
 * @author TechNova Development Team
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final PaymentTransactionRepository paymentTransactionRepository;
    private final OrderMapper orderMapper;

    /**
     * {@inheritDoc}
     *
     * <p><b>Quy trình tạo đơn hàng (ACID Transaction):</b>
     * <ol>
     *   <li>Validate thông tin khách hàng</li>
     *   <li>Với từng sản phẩm: Pessimistic Lock → kiểm tra tồn kho → trừ tồn kho</li>
     *   <li>Tính tổng tiền</li>
     *   <li>Tạo Order và OrderItems</li>
     *   <li>Nếu ONLINE_GATEWAY: sinh payment URL</li>
     * </ol>
     */
    @Override
    @Transactional // ← Transaction bao toàn bộ quy trình - nếu lỗi sẽ rollback
    public OrderResponse createOrder(CreateOrderRequest request, Long customerId) {
        log.info("Tạo đơn hàng cho customerId={}, số sản phẩm={}",
            customerId, request.getItems().size());

        // Bước 1: Load thông tin khách hàng
        User customer = userRepository.findById(customerId)
            .orElseThrow(() -> new ResourceNotFoundException("Khách hàng", "id", customerId));

        // Bước 2: Xác định payment method
        PaymentMethod paymentMethod = PaymentMethod.valueOf(request.getPaymentMethod());

        // Bước 3: Xử lý từng sản phẩm với PESSIMISTIC LOCK
        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (CreateOrderRequest.OrderItemRequest itemReq : request.getItems()) {
            // ⚠️ PESSIMISTIC_WRITE Lock: Khóa row tồn kho để tránh race condition over-selling
            // Đây là điểm quan trọng nhất theo SRS FR-006: "Row lock tránh Over-selling"
            Product product = productRepository.findByIdWithPessimisticLock(itemReq.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Sản phẩm", "id", itemReq.getProductId()));

            // Kiểm tra sản phẩm còn active
            if (product.getStatus() != com.technova.smarteshop.entity.enums.ActiveStatus.ACTIVE) {
                throw new BadRequestException("Sản phẩm '" + product.getName() + "' hiện không còn bán");
            }

            // Kiểm tra tồn kho đủ
            if (product.getStockQuantity() < itemReq.getQuantity()) {
                throw new InsufficientStockException(
                    product.getName(), itemReq.getQuantity(), product.getStockQuantity()
                );
            }

            // Trừ tồn kho (trong transaction, an toàn với Pessimistic Lock)
            product.setStockQuantity(product.getStockQuantity() - itemReq.getQuantity());
            productRepository.save(product);

            // Tính thành tiền (snapshot giá tại thời điểm mua)
            BigDecimal subtotal = product.getPrice().multiply(BigDecimal.valueOf(itemReq.getQuantity()));
            totalAmount = totalAmount.add(subtotal);

            // Tạo OrderItem (snapshot giá)
            OrderItem item = OrderItem.builder()
                .product(product)
                .quantity(itemReq.getQuantity())
                .unitPrice(product.getPrice())
                .subtotal(subtotal)
                .build();
            orderItems.add(item);
        }

        // Bước 4: Tạo Order
        Order order = Order.builder()
            .user(customer)
            .status(OrderStatus.PENDING)
            .totalAmount(totalAmount)
            .paymentMethod(paymentMethod)
            .paymentStatus(PaymentStatus.PENDING)
            .shippingAddress(request.getShippingAddress())
            .shippingPhone(request.getShippingPhone())
            .build();

        // Thiết lập quan hệ 2 chiều Order ↔ OrderItem
        for (OrderItem item : orderItems) {
            order.addOrderItem(item);
        }

        Order savedOrder = orderRepository.save(order);
        log.info("Tạo đơn hàng thành công: orderId={}, totalAmount={}", savedOrder.getId(), totalAmount);

        // Bước 5: Build response
        OrderResponse response = orderMapper.toResponse(savedOrder);

        // Nếu thanh toán online, tạo payment URL giả (trong production sẽ gọi VNPAY API)
        if (PaymentMethod.ONLINE_GATEWAY.equals(paymentMethod)) {
            String paymentUrl = generatePaymentUrl(savedOrder.getId(), totalAmount);
            return OrderResponse.builder()
                .orderId(savedOrder.getId())
                .totalAmount(totalAmount)
                .paymentMethod(paymentMethod.name())
                .paymentStatus(PaymentStatus.PENDING.name())
                .paymentUrl(paymentUrl)
                .build();
        }

        return response;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public PagedResponse<OrderResponse> getCustomerOrders(
        Long customerId, String status, int page, int size
    ) {
        Pageable pageable = PageRequest.of(Math.max(0, page - 1), size);
        Page<Order> orderPage = orderRepository.findByUserIdOrderByCreatedAtDesc(customerId, pageable);
        return PagedResponse.from(orderPage.map(orderMapper::toResponse));
    }

    /**
     * {@inheritDoc}
     *
     * <p>Kiểm tra ownership: khách hàng chỉ được xem đơn của chính mình.
     */
    @Override
    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long orderId, Long customerId) {
        Order order = orderRepository.findByIdAndUserId(orderId, customerId)
            .orElseThrow(() -> new ResourceNotFoundException("Đơn hàng", "id", orderId));
        return orderMapper.toResponse(order);
    }

    /**
     * {@inheritDoc}
     *
     * <p><b>Điều kiện hủy:</b> Chỉ hủy được khi đơn hàng ở trạng thái PENDING.
     * Khi hủy: cộng trả lại tồn kho cho tất cả sản phẩm trong đơn.
     */
    @Override
    @Transactional
    public void cancelOrder(Long orderId, Long customerId) {
        Order order = orderRepository.findByIdAndUserId(orderId, customerId)
            .orElseThrow(() -> new ResourceNotFoundException("Đơn hàng", "id", orderId));

        // Chỉ cho phép hủy khi đang ở trạng thái PENDING
        if (!order.isCancellable()) {
            throw new BadRequestException(
                "Không thể hủy đơn hàng ở trạng thái '" + order.getStatus() + "'. " +
                "Chỉ có thể hủy đơn hàng đang chờ xử lý (PENDING)"
            );
        }

        // Cộng trả lại tồn kho cho từng sản phẩm
        for (OrderItem item : order.getOrderItems()) {
            Product product = item.getProduct();
            product.setStockQuantity(product.getStockQuantity() + item.getQuantity());
            productRepository.save(product);
        }

        // Cập nhật trạng thái đơn hàng
        order.setStatus(OrderStatus.CANCELLED);
        order.setPaymentStatus(PaymentStatus.FAILED);
        orderRepository.save(order);

        log.info("Hủy đơn hàng thành công: orderId={}, customerId={}", orderId, customerId);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public PagedResponse<OrderResponse> getAllOrdersForAdmin(
        String status, String startDate, String endDate, int page, int size
    ) {
        OrderStatus orderStatus = null;
        if (StringUtils.hasText(status)) {
            try {
                orderStatus = OrderStatus.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException ex) {
                throw new BadRequestException("Trạng thái đơn hàng không hợp lệ: " + status);
            }
        }

        LocalDateTime start = parseDate(startDate, true);
        LocalDateTime end = parseDate(endDate, false);

        Pageable pageable = PageRequest.of(Math.max(0, page - 1), size,
            Sort.by(Sort.Direction.DESC, "createdAt"));

        Page<Order> orderPage = orderRepository.findAllForAdmin(orderStatus, start, end, pageable);
        return PagedResponse.from(orderPage.map(orderMapper::toAdminResponse));
    }

    /**
     * {@inheritDoc}
     *
     * <p><b>Luồng chuyển trạng thái hợp lệ:</b>
     * PROCESSING → SHIPPED → DELIVERED
     */
    @Override
    @Transactional
    public void updateOrderStatus(Long orderId, String newStatus) {
        OrderStatus targetStatus;
        try {
            targetStatus = OrderStatus.valueOf(newStatus.toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Trạng thái không hợp lệ: " + newStatus);
        }

        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new ResourceNotFoundException("Đơn hàng", "id", orderId));

        // Validate state transition
        validateStatusTransition(order.getStatus(), targetStatus);

        order.setStatus(targetStatus);
        orderRepository.save(order);
        log.info("Cập nhật trạng thái đơn hàng: orderId={}, {} → {}",
            orderId, order.getStatus(), targetStatus);
    }

    /**
     * {@inheritDoc}
     *
     * <p><b>Idempotency:</b> Kiểm tra transactionReference đã xử lý chưa
     * để tránh xử lý cùng 1 giao dịch 2 lần (cổng thanh toán có thể retry).
     */
    @Override
    @Transactional
    public void processPaymentCallback(
        Long orderId, String transactionReference,
        BigDecimal amount, boolean isSuccess,
        Map<String, Object> gatewayResponse
    ) {
        log.info("Xử lý payment callback: orderId={}, txRef={}, success={}",
            orderId, transactionReference, isSuccess);

        // Idempotency check: tránh xử lý 2 lần cùng transaction
        if (paymentTransactionRepository.existsByTransactionReference(transactionReference)) {
            log.warn("Transaction {} đã được xử lý trước đó, bỏ qua", transactionReference);
            return;
        }

        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new ResourceNotFoundException("Đơn hàng", "id", orderId));

        // Lưu record giao dịch thanh toán
        PaymentTransaction transaction = PaymentTransaction.builder()
            .order(order)
            .transactionReference(transactionReference)
            .amount(amount)
            .status(isSuccess ? "SUCCESS" : "FAILED")
            .gatewayResponse(gatewayResponse)
            .build();
        paymentTransactionRepository.save(transaction);

        if (isSuccess) {
            // Giao dịch thành công: chuyển sang PROCESSING + PAID + trừ tồn kho
            order.setStatus(OrderStatus.PROCESSING);
            order.setPaymentStatus(PaymentStatus.PAID);
            log.info("Thanh toán thành công cho orderId={}", orderId);
        } else {
            // Giao dịch thất bại: CANCELLED + FAILED + cộng trả tồn kho
            order.setStatus(OrderStatus.CANCELLED);
            order.setPaymentStatus(PaymentStatus.FAILED);

            // Cộng trả tồn kho
            for (OrderItem item : order.getOrderItems()) {
                Product product = item.getProduct();
                product.setStockQuantity(product.getStockQuantity() + item.getQuantity());
                productRepository.save(product);
            }
            log.warn("Thanh toán thất bại cho orderId={}, hoàn trả tồn kho", orderId);
        }

        orderRepository.save(order);
    }

    // ===== PRIVATE HELPERS =====

    /**
     * Validate chuyển trạng thái đơn hàng theo luồng nghiệp vụ.
     *
     * @param current trạng thái hiện tại
     * @param target  trạng thái muốn chuyển sang
     */
    private void validateStatusTransition(OrderStatus current, OrderStatus target) {
        boolean valid = switch (current) {
            case PROCESSING -> target == OrderStatus.SHIPPED || target == OrderStatus.CANCELLED;
            case SHIPPED    -> target == OrderStatus.DELIVERED;
            default         -> false;
        };

        if (!valid) {
            throw new BadRequestException(
                String.format("Không thể chuyển trạng thái từ '%s' sang '%s'", current, target)
            );
        }
    }

    /**
     * Parse date string thành LocalDateTime.
     *
     * @param dateStr   date string dạng "yyyy-MM-dd"
     * @param startOfDay true = 00:00:00, false = 23:59:59
     * @return LocalDateTime hoặc null nếu dateStr rỗng
     */
    private LocalDateTime parseDate(String dateStr, boolean startOfDay) {
        if (!StringUtils.hasText(dateStr)) return null;
        try {
            LocalDate date = LocalDate.parse(dateStr, DateTimeFormatter.ISO_LOCAL_DATE);
            return startOfDay ? date.atStartOfDay() : date.atTime(23, 59, 59);
        } catch (Exception ex) {
            throw new BadRequestException("Định dạng ngày không hợp lệ: " + dateStr + " (phải là yyyy-MM-dd)");
        }
    }

    /**
     * Tạo URL thanh toán VNPAY (placeholder - cần tích hợp VNPAY SDK thực tế).
     *
     * @param orderId     ID đơn hàng
     * @param totalAmount tổng tiền
     * @return payment URL
     */
    private String generatePaymentUrl(Long orderId, BigDecimal amount) {
        // TODO: Tích hợp VNPAY/MoMo SDK thực tế ở đây
        return String.format(
            "https://sandbox.vnpay.vn/payment/gateway?orderId=%d&amount=%s&returnUrl=https://technova.com/payment/result",
            orderId, amount.toPlainString()
        );
    }
}
