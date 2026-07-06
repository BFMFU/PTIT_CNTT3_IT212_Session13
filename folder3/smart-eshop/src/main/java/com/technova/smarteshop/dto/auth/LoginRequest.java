package com.technova.smarteshop.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * DTO cho request đăng nhập ({@code POST /api/v1/auth/login}).
 *
 * @author TechNova Development Team
 */
@Getter
@Setter
public class LoginRequest {

    /**
     * Email đăng nhập của người dùng.
     */
    @NotBlank(message = "Email không được để trống")
    @Email(message = "Định dạng email không hợp lệ")
    private String email;

    /**
     * Mật khẩu đăng nhập (plain text - sẽ được so khớp với Bcrypt hash trong DB).
     */
    @NotBlank(message = "Mật khẩu không được để trống")
    private String password;
}
