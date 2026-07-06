package com.technova.smarteshop.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * DTO cho request đăng ký tài khoản mới ({@code POST /api/v1/auth/register}).
 *
 * <p>Validation đầy đủ theo SRS FR-001:
 * <ul>
 *   <li>Email: định dạng hợp lệ, bắt buộc</li>
 *   <li>Password: tối thiểu 8 ký tự, có chữ hoa, chữ thường và chữ số</li>
 *   <li>Phone: định dạng số điện thoại Việt Nam</li>
 * </ul>
 *
 * @author TechNova Development Team
 */
@Getter
@Setter
public class RegisterRequest {

    /**
     * Họ và tên đầy đủ của khách hàng.
     */
    @NotBlank(message = "Họ tên không được để trống")
    @Size(min = 2, max = 100, message = "Họ tên phải từ 2 đến 100 ký tự")
    private String name;

    /**
     * Email đăng nhập - phải là duy nhất trong hệ thống.
     */
    @NotBlank(message = "Email không được để trống")
    @Email(message = "Định dạng email không hợp lệ")
    @Size(max = 150, message = "Email tối đa 150 ký tự")
    private String email;

    /**
     * Số điện thoại liên hệ - định dạng số điện thoại Việt Nam.
     */
    @NotBlank(message = "Số điện thoại không được để trống")
    @Pattern(
        regexp = "^(0|\\+84)[3-9][0-9]{8}$",
        message = "Số điện thoại không hợp lệ (định dạng Việt Nam)"
    )
    private String phone;

    /**
     * Mật khẩu: tối thiểu 8 ký tự, có chữ hoa, chữ thường và chữ số.
     * Regex: (?=.*[a-z]) - có chữ thường, (?=.*[A-Z]) - có chữ hoa, (?=.*\d) - có chữ số
     */
    @NotBlank(message = "Mật khẩu không được để trống")
    @Pattern(
        regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{8,}$",
        message = "Mật khẩu tối thiểu 8 ký tự, gồm chữ hoa, chữ thường và chữ số"
    )
    private String password;

    /**
     * Địa chỉ giao hàng mặc định.
     */
    @NotBlank(message = "Địa chỉ không được để trống")
    @Size(max = 500, message = "Địa chỉ tối đa 500 ký tự")
    private String address;
}
