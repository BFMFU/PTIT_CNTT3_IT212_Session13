package com.technova.smarteshop.security;

import com.technova.smarteshop.entity.User;
import com.technova.smarteshop.entity.enums.ActiveStatus;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * Implementation của Spring Security {@link UserDetails}.
 *
 * <p>Wrapper của {@link User} entity để tích hợp với Spring Security context.
 * Cung cấp thông tin xác thực và phân quyền cho Security Framework.
 *
 * <p><b>Tại sao không dùng User entity trực tiếp:</b> Tách biệt domain entity
 * với security concern. UserPrincipal chứa logic bảo mật, User entity chứa data.
 *
 * @author TechNova Development Team
 */
@Getter
public class UserPrincipal implements UserDetails {

    /** ID người dùng - để lấy nhanh khi cần */
    private final Long id;

    /** Email - dùng làm "username" trong Spring Security */
    private final String email;

    /** Password hash - để Spring Security so sánh trong quá trình auth */
    private final String password;

    /** Role của user - được convert thành GrantedAuthority */
    private final String role;

    /** Danh sách quyền (authorities) của user */
    private final Collection<? extends GrantedAuthority> authorities;

    /** Trạng thái tài khoản - true nếu ACTIVE */
    private final boolean enabled;

    /** Tài khoản có bị khóa không (brute force protection) */
    private final boolean accountNonLocked;

    /**
     * Constructor private - chỉ tạo qua factory method {@link #create(User)}.
     */
    private UserPrincipal(User user) {
        this.id = user.getId();
        this.email = user.getEmail();
        this.password = user.getPasswordHash();
        this.role = user.getRole().getName();

        // Spring Security dùng "ROLE_" prefix cho roles
        this.authorities = List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().getName()));

        // Tài khoản được kích hoạt khi status = ACTIVE
        this.enabled = ActiveStatus.ACTIVE.equals(user.getStatus());

        // Tài khoản không bị khóa nếu lockTime null hoặc đã qua 15 phút
        this.accountNonLocked = user.getLockTime() == null ||
            user.getLockTime().isBefore(java.time.LocalDateTime.now().minusMinutes(15));
    }

    /**
     * Factory method tạo UserPrincipal từ User entity.
     *
     * @param user User entity từ database
     * @return UserPrincipal instance
     */
    public static UserPrincipal create(User user) {
        return new UserPrincipal(user);
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return password;
    }

    /**
     * Spring Security dùng "username" nhưng thực tế là email trong hệ thống này.
     *
     * @return email của người dùng
     */
    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true; // Tài khoản không có hạn sử dụng
    }

    @Override
    public boolean isAccountNonLocked() {
        return accountNonLocked;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true; // Credentials không hết hạn (JWT tự quản lý expiry)
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }
}
