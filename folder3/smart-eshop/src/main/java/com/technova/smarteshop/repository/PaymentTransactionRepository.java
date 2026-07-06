package com.technova.smarteshop.repository;

import com.technova.smarteshop.entity.PaymentTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository quản lý truy vấn cho {@link PaymentTransaction}.
 *
 * @author TechNova Development Team
 */
@Repository
public interface PaymentTransactionRepository extends JpaRepository<PaymentTransaction, Long> {

    /**
     * Tìm giao dịch theo mã tham chiếu từ cổng thanh toán.
     * Dùng để kiểm tra idempotency (tránh xử lý cùng một giao dịch 2 lần).
     *
     * @param transactionReference mã giao dịch từ VNPAY/MoMo
     * @return Optional chứa PaymentTransaction nếu tồn tại
     */
    Optional<PaymentTransaction> findByTransactionReference(String transactionReference);

    /**
     * Kiểm tra mã giao dịch đã được xử lý chưa (idempotency check).
     *
     * @param transactionReference mã giao dịch
     * @return true nếu đã tồn tại
     */
    boolean existsByTransactionReference(String transactionReference);
}
