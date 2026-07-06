package com.technova.smarteshop.service;

import com.technova.smarteshop.dto.auth.LoginRequest;
import com.technova.smarteshop.dto.auth.LoginResponse;
import com.technova.smarteshop.dto.auth.RegisterRequest;
import com.technova.smarteshop.dto.common.ApiResponse;

/**
 * Service interface định nghĩa các thao tác xác thực người dùng.
 *
 * <p>Áp dụng nguyên tắc Interface Segregation (ISP) của SOLID:
 * Interface riêng cho Auth logic, tách biệt với User management.
 *
 * @author TechNova Development Team
 */
public interface AuthService {

    /**
     * Đăng ký tài khoản khách hàng mới.
     *
     * @param request thông tin đăng ký
     * @return ApiResponse với thông tin tài khoản vừa tạo
     */
    ApiResponse<?> register(RegisterRequest request);

    /**
     * Đăng nhập và lấy JWT tokens.
     *
     * @param request thông tin đăng nhập (email, password)
     * @return LoginResponse chứa accessToken, refreshToken và thông tin user
     */
    LoginResponse login(LoginRequest request);

    /**
     * Đăng xuất - thu hồi Refresh Token trên server.
     *
     * @param refreshToken refresh token cần thu hồi
     */
    void logout(String refreshToken);

    /**
     * Lấy Access Token mới từ Refresh Token.
     *
     * @param refreshToken refresh token còn hiệu lực
     * @return Access Token mới
     */
    String refreshAccessToken(String refreshToken);
}
