package com.technova.smarteshop.util;

import com.technova.smarteshop.security.UserPrincipal;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Utility class để lấy thông tin người dùng đang đăng nhập từ SecurityContext.
 *
 * <p>Được dùng trong Controller để lấy userId của người dùng hiện tại
 * mà không cần inject thêm service.
 *
 * @author TechNova Development Team
 */
public final class SecurityUtil {

    private SecurityUtil() {
        // Utility class
    }

    /**
     * Lấy {@link UserPrincipal} của người dùng đang đăng nhập.
     *
     * @return UserPrincipal hiện tại
     * @throws IllegalStateException nếu không có authentication trong context
     */
    public static UserPrincipal getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof UserPrincipal)) {
            throw new IllegalStateException("Không có người dùng đang đăng nhập");
        }
        return (UserPrincipal) authentication.getPrincipal();
    }

    /**
     * Lấy ID của người dùng đang đăng nhập.
     *
     * @return Long userId
     */
    public static Long getCurrentUserId() {
        return getCurrentUser().getId();
    }

    /**
     * Lấy email của người dùng đang đăng nhập.
     *
     * @return String email
     */
    public static String getCurrentUserEmail() {
        return getCurrentUser().getEmail();
    }

    /**
     * Kiểm tra người dùng hiện tại có Role cụ thể không.
     *
     * @param role role cần kiểm tra (không cần tiền tố "ROLE_")
     * @return true nếu có role
     */
    public static boolean hasRole(String role) {
        return getCurrentUser().getAuthorities().stream()
            .anyMatch(auth -> auth.getAuthority().equals("ROLE_" + role));
    }
}
