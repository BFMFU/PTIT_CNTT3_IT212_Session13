package com.technova.smarteshop.dto.auth;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;

/**
 * DTO cho response đăng nhập thành công.
 *
 * <p>Trả về:
 * <ul>
 *   <li>accessToken: JWT dùng để gọi các API bảo mật (hạn 1 giờ)</li>
 *   <li>refreshToken: Token để lấy accessToken mới (hạn 7 ngày)</li>
 *   <li>user: Thông tin cơ bản của người dùng</li>
 * </ul>
 *
 * @author TechNova Development Team
 */
@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LoginResponse {

    /** JWT Access Token để gọi API bảo mật */
    private final String accessToken;

    /** Refresh Token để lấy Access Token mới khi hết hạn */
    private final String refreshToken;

    /** Thông tin cơ bản người dùng đã đăng nhập */
    private final UserInfo user;

    /**
     * Thông tin cơ bản của người dùng trong response đăng nhập.
     */
    @Getter
    @Builder
    public static class UserInfo {
        /** ID người dùng */
        private final Long id;
        /** Họ tên */
        private final String name;
        /** Email */
        private final String email;
        /** Vai trò (CUSTOMER, WAREHOUSE_STAFF, MANAGER) */
        private final String role;
    }
}
