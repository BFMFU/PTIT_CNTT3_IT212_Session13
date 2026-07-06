package com.technova.smarteshop.dto.user;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

/**
 * DTO cho request tạo tài khoản nhân viên mới (Manager sử dụng).
 * {@code POST /api/v1/admin/staff}
 *
 * @author TechNova Development Team
 */
@Getter
@Setter
public class CreateStaffRequest {

    @NotBlank(message = "Họ tên không được để trống")
    @Size(min = 2, max = 100, message = "Họ tên phải từ 2 đến 100 ký tự")
    private String name;

    @NotBlank(message = "Email không được để trống")
    @Email(message = "Định dạng email không hợp lệ")
    private String email;

    @NotBlank(message = "Số điện thoại không được để trống")
    @Pattern(regexp = "^(0|\\+84)[3-9][0-9]{8}$", message = "Số điện thoại không hợp lệ")
    private String phone;

    @NotBlank(message = "Mật khẩu không được để trống")
    @Pattern(
        regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{8,}$",
        message = "Mật khẩu tối thiểu 8 ký tự, gồm chữ hoa, chữ thường và chữ số"
    )
    private String password;

    @NotBlank(message = "Vai trò không được để trống")
    @Pattern(
        regexp = "^(WAREHOUSE_STAFF|MANAGER)$",
        message = "Vai trò phải là WAREHOUSE_STAFF hoặc MANAGER"
    )
    private String role;

    @NotBlank(message = "Địa chỉ không được để trống")
    private String address;
}
