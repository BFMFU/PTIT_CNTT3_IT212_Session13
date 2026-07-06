package com.technova.smarteshop;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Smart E-Shop Application - TechNova Retail
 *
 * <p>Điểm khởi đầu của ứng dụng Spring Boot. Kích hoạt các module:
 * <ul>
 *   <li>@EnableAsync: Cho phép xử lý bất đồng bộ (gửi email, xử lý webhook)</li>
 *   <li>@EnableScheduling: Cho phép các tác vụ định kỳ (báo cáo, kiểm tra tồn kho)</li>
 * </ul>
 *
 * @author TechNova Development Team
 * @version 1.0.0
 */
@SpringBootApplication
@EnableAsync
@EnableScheduling
public class SmartEShopApplication {

    public static void main(String[] args) {
        SpringApplication.run(SmartEShopApplication.class, args);
    }
}
