package com.technova.smarteshop.controller;

import com.technova.smarteshop.dto.auth.LoginRequest;
import com.technova.smarteshop.dto.auth.LoginResponse;
import com.technova.smarteshop.dto.auth.RegisterRequest;
import com.technova.smarteshop.dto.common.ApiResponse;
import com.technova.smarteshop.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Controller xử lý các API xác thực người dùng.
 *
 * <p><b>Nguyên tắc Clean Code:</b>
 * <ul>
 *   <li>Controller chỉ nhận request, gọi service, trả response - KHÔNG viết business logic</li>
 *   <li>Validation thực hiện qua @Valid và Bean Validation</li>
 *   <li>Exception handling tập trung tại {@link com.technova.smarteshop.exception.GlobalExceptionHandler}</li>
 * </ul>
 *
 * @author TechNova Development Team
 */
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Authentication", description = "API đăng ký, đăng nhập và quản lý token")
public class AuthController {

    /** Service xử lý logic xác thực - không hardcode, inject qua constructor */
    private final AuthService authService;

    /**
     * Đăng ký tài khoản khách hàng mới.
     *
     * <p>POST /api/v1/auth/register
     *
     * @param request thông tin đăng ký (name, email, phone, password, address)
     * @return 201 Created với thông tin tài khoản vừa tạo
     */
    @PostMapping("/register")
    @Operation(summary = "Đăng ký tài khoản", description = "Tạo tài khoản khách hàng mới với role CUSTOMER")
    public ResponseEntity<ApiResponse<?>> register(@Valid @RequestBody RegisterRequest request) {
        log.info("POST /api/v1/auth/register - email: {}", request.getEmail());
        ApiResponse<?> response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Đăng nhập và lấy JWT tokens.
     *
     * <p>POST /api/v1/auth/login
     *
     * @param request thông tin đăng nhập (email, password)
     * @return 200 OK với accessToken, refreshToken và user info
     */
    @PostMapping("/login")
    @Operation(summary = "Đăng nhập", description = "Xác thực và trả về JWT Access Token + Refresh Token")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest request) {
        log.info("POST /api/v1/auth/login - email: {}", request.getEmail());
        LoginResponse loginResponse = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success(loginResponse));
    }

    /**
     * Lấy Access Token mới từ Refresh Token.
     *
     * <p>POST /api/v1/auth/refresh-token
     *
     * @param body JSON body chứa refreshToken
     * @return 200 OK với accessToken mới
     */
    @PostMapping("/refresh-token")
    @Operation(summary = "Làm mới token", description = "Lấy Access Token mới khi token cũ hết hạn")
    public ResponseEntity<ApiResponse<?>> refreshToken(@RequestBody Map<String, String> body) {
        String refreshToken = body.get("refreshToken");
        if (refreshToken == null || refreshToken.isBlank()) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("refreshToken không được để trống"));
        }
        String newAccessToken = authService.refreshAccessToken(refreshToken);
        return ResponseEntity.ok(ApiResponse.success(Map.of("accessToken", newAccessToken)));
    }

    /**
     * Đăng xuất - thu hồi Refresh Token.
     *
     * <p>POST /api/v1/auth/logout
     *
     * @param body JSON body chứa refreshToken cần thu hồi
     * @return 200 OK
     */
    @PostMapping("/logout")
    @Operation(summary = "Đăng xuất", description = "Thu hồi Refresh Token khỏi server")
    public ResponseEntity<ApiResponse<Void>> logout(@RequestBody Map<String, String> body) {
        String refreshToken = body.get("refreshToken");
        authService.logout(refreshToken);
        return ResponseEntity.ok(ApiResponse.success("Đăng xuất thành công"));
    }
}
