package com.technova.smarteshop.controller;

import com.technova.smarteshop.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Controller xử lý Payment Webhook (IPN) từ cổng thanh toán VNPAY/MoMo.
 *
 * <p><b>Bảo mật:</b> API này không cần JWT nhưng phải xác thực checksum
 * từ cổng thanh toán để chống giả mạo request.
 *
 * <p><b>Lưu ý quan trọng:</b> Luôn trả về HTTP 200 cho cổng thanh toán
 * (dù xử lý thành công hay thất bại) để tránh cổng thanh toán retry không cần thiết.
 * Kết quả xử lý thực tế được trả về trong field "RspCode".
 *
 * @author TechNova Development Team
 */
@RestController
@RequestMapping("/api/v1/payment")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Payment Webhook", description = "IPN Webhook tiếp nhận kết quả thanh toán từ VNPAY/MoMo")
public class PaymentController {

    private final OrderService orderService;

    /**
     * Tiếp nhận kết quả thanh toán từ cổng thanh toán (IPN - Instant Payment Notification).
     *
     * <p>POST /api/v1/payment/webhook
     *
     * <p><b>Luồng xử lý:</b>
     * <ol>
     *   <li>Nhận JSON payload từ cổng thanh toán</li>
     *   <li>Xác thực secureHash (checksum bảo mật)</li>
     *   <li>Cập nhật trạng thái đơn hàng theo kết quả</li>
     *   <li>Luôn trả về 200 để cổng thanh toán không retry</li>
     * </ol>
     *
     * @param payload JSON body từ VNPAY/MoMo chứa kết quả giao dịch
     * @return ResponseBody với RspCode (00 = thành công, 99 = thất bại)
     */
    @PostMapping("/webhook")
    @Operation(summary = "Payment IPN Webhook", description = "Tiếp nhận kết quả thanh toán từ VNPAY/MoMo")
    public ResponseEntity<Map<String, String>> handlePaymentWebhook(
        @RequestBody Map<String, Object> payload
    ) {
        log.info("Nhận Payment Webhook: orderId={}, txRef={}",
            payload.get("orderId"), payload.get("transactionId"));

        try {
            // Trích xuất thông tin từ payload
            Long orderId = Long.parseLong(payload.get("orderId").toString());
            String transactionRef = payload.get("transactionId").toString();
            BigDecimal amount = new BigDecimal(payload.get("amount").toString());
            String status = payload.get("status").toString();
            String secureHash = payload.get("secureHash") != null
                ? payload.get("secureHash").toString() : "";

            // TODO: Xác thực secureHash với VNPAY secret key
            // boolean isValidHash = VnPayUtil.validateHash(payload, vnpayHashSecret);
            // if (!isValidHash) { return ResponseEntity.ok(Map.of("RspCode", "97", "Message", "Invalid Checksum")); }

            boolean isSuccess = "SUCCESS".equalsIgnoreCase(status);

            // Xử lý kết quả thanh toán
            orderService.processPaymentCallback(orderId, transactionRef, amount, isSuccess, payload);

            // Luôn trả về 200 (cổng thanh toán dựa vào RspCode, không phải HTTP status)
            return ResponseEntity.ok(Map.of(
                "RspCode", "00",
                "Message", "Confirm Success"
            ));

        } catch (Exception ex) {
            log.error("Lỗi xử lý Payment Webhook: {}", ex.getMessage(), ex);
            // Vẫn trả về 200 nhưng với RspCode lỗi để tránh cổng thanh toán retry vô tận
            return ResponseEntity.ok(Map.of(
                "RspCode", "99",
                "Message", "Unknown error"
            ));
        }
    }
}
