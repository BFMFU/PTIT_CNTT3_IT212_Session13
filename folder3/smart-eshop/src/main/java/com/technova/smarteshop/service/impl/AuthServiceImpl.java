package com.technova.smarteshop.service.impl;

import com.technova.smarteshop.dto.auth.LoginRequest;
import com.technova.smarteshop.dto.auth.LoginResponse;
import com.technova.smarteshop.dto.auth.RegisterRequest;
import com.technova.smarteshop.dto.common.ApiResponse;
import com.technova.smarteshop.entity.User;
import com.technova.smarteshop.entity.enums.ActiveStatus;
import com.technova.smarteshop.entity.enums.UserRole;
import com.technova.smarteshop.exception.BadRequestException;
import com.technova.smarteshop.exception.ForbiddenException;
import com.technova.smarteshop.repository.RoleRepository;
import com.technova.smarteshop.repository.UserRepository;
import com.technova.smarteshop.security.JwtTokenProvider;
import com.technova.smarteshop.security.UserPrincipal;
import com.technova.smarteshop.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Implementation của {@link AuthService}.
 *
 * <p><b>Áp dụng SOLID:</b>
 * <ul>
 *   <li>Single Responsibility: Chỉ xử lý authentication logic</li>
 *   <li>Dependency Inversion: Inject qua constructor (không hardcode dependency)</li>
 * </ul>
 *
 * <p><b>Business rules (FR-001, FR-002):</b>
 * <ul>
 *   <li>Password băm Bcrypt trước khi lưu</li>
 *   <li>Khóa tài khoản sau 5 lần đăng nhập sai (Brute Force protection)</li>
 *   <li>Default role = CUSTOMER khi đăng ký</li>
 * </ul>
 *
 * @author TechNova Development Team
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;

    /** Số lần đăng nhập sai tối đa trước khi khóa */
    @Value("${app.security.max-failed-login-attempts:5}")
    private int maxFailedAttempts;

    /** Thời gian khóa tài khoản (phút) */
    @Value("${app.security.lock-duration-minutes:15}")
    private int lockDurationMinutes;

    /**
     * {@inheritDoc}
     *
     * <p><b>Quy trình đăng ký:</b>
     * <ol>
     *   <li>Kiểm tra email đã tồn tại chưa</li>
     *   <li>Băm mật khẩu bằng Bcrypt</li>
     *   <li>Lưu user với role CUSTOMER và status ACTIVE</li>
     *   <li>Gửi email chào mừng (async)</li>
     * </ol>
     */
    @Override
    @Transactional
    public ApiResponse<?> register(RegisterRequest request) {
        log.info("Đang xử lý đăng ký tài khoản cho email: {}", request.getEmail());

        // Kiểm tra email đã tồn tại chưa
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email này đã được đăng ký sử dụng trong hệ thống");
        }

        // Lấy Role CUSTOMER từ DB
        com.technova.smarteshop.entity.Role customerRole = roleRepository.findByName("CUSTOMER")
            .orElseGet(() -> {
                com.technova.smarteshop.entity.Role role = com.technova.smarteshop.entity.Role.builder()
                    .name("CUSTOMER")
                    .description("Khách hàng mua sắm")
                    .build();
                return roleRepository.save(role);
            });

        // Tạo User mới với role mặc định CUSTOMER
        User newUser = User.builder()
            .name(request.getName())
            .email(request.getEmail())
            .phone(request.getPhone())
            // Băm mật khẩu với Bcrypt - không bao giờ lưu plain text
            .passwordHash(passwordEncoder.encode(request.getPassword()))
            .address(request.getAddress())
            .role(customerRole)
            .status(ActiveStatus.ACTIVE)
            .failedLoginAttempts(0)
            .build();

        User savedUser = userRepository.save(newUser);
        log.info("Đăng ký tài khoản thành công cho userId: {}", savedUser.getId());

        // Trả về thông tin tài khoản vừa tạo
        return ApiResponse.success("Đăng ký tài khoản thành công", Map.of(
            "userId", savedUser.getId(),
            "email", savedUser.getEmail(),
            "role", savedUser.getRole().getName()
        ));
    }

    /**
     * {@inheritDoc}
     *
     * <p><b>Quy trình đăng nhập:</b>
     * <ol>
     *   <li>Kiểm tra tài khoản tồn tại và không bị khóa</li>
     *   <li>Xác thực mật khẩu qua AuthenticationManager</li>
     *   <li>Reset fail count nếu đăng nhập thành công</li>
     *   <li>Sinh JWT Access + Refresh Token</li>
     * </ol>
     */
    @Override
    @Transactional
    public LoginResponse login(LoginRequest request) {
        log.info("Đang xử lý đăng nhập cho email: {}", request.getEmail());

        // Kiểm tra trước khi xác thực (để trả về thông báo rõ ràng hơn)
        User user = userRepository.findByEmail(request.getEmail())
            .orElseThrow(() -> new BadRequestException("Email hoặc mật khẩu không chính xác"));

        // Kiểm tra tài khoản có bị khóa không
        if (isAccountLocked(user)) {
            throw new ForbiddenException(
                "Tài khoản tạm thời bị khóa do đăng nhập sai quá nhiều lần. " +
                "Vui lòng thử lại sau " + lockDurationMinutes + " phút"
            );
        }

        // Kiểm tra status ACTIVE
        if (ActiveStatus.INACTIVE.equals(user.getStatus())) {
            throw new ForbiddenException("Tài khoản của bạn đã bị vô hiệu hóa. Vui lòng liên hệ bộ phận hỗ trợ");
        }

        // Xác thực mật khẩu qua Spring Security AuthenticationManager
        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );
        } catch (Exception ex) {
            // Tăng số lần đăng nhập sai
            handleFailedLoginAttempt(user);
            throw new BadRequestException("Email hoặc mật khẩu không chính xác");
        }

        // Đăng nhập thành công - reset số lần sai
        userRepository.resetFailedLoginAttempts(user.getId());

        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();

        // Sinh JWT tokens
        String accessToken = jwtTokenProvider.generateAccessToken(userPrincipal);
        String refreshToken = jwtTokenProvider.generateRefreshToken(userPrincipal.getEmail());

        log.info("Đăng nhập thành công cho userId: {}, role: {}", user.getId(), user.getRole().getName());

        return LoginResponse.builder()
            .accessToken(accessToken)
            .refreshToken(refreshToken)
            .user(LoginResponse.UserInfo.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole().getName())
                .build())
            .build();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public void logout(String refreshToken) {
        // Trong production: thêm refresh token vào blacklist (Redis)
        // Hiện tại: client xóa token phía client là đủ cho PoC
        log.info("Đăng xuất - thu hồi refresh token");
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public String refreshAccessToken(String refreshToken) {
        if (!jwtTokenProvider.validateTokenFormat(refreshToken)) {
            throw new BadRequestException("Refresh token không hợp lệ hoặc đã hết hạn");
        }

        String email = jwtTokenProvider.extractEmail(refreshToken);
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new BadRequestException("Tài khoản không tồn tại"));

        if (ActiveStatus.INACTIVE.equals(user.getStatus())) {
            throw new ForbiddenException("Tài khoản đã bị vô hiệu hóa");
        }

        UserPrincipal userPrincipal = UserPrincipal.create(user);
        return jwtTokenProvider.generateAccessToken(userPrincipal);
    }

    // ===== PRIVATE HELPER METHODS =====

    /**
     * Kiểm tra tài khoản có đang bị khóa không.
     *
     * <p>Tài khoản bị khóa khi:
     * <ul>
     *   <li>failedLoginAttempts >= maxFailedAttempts</li>
     *   <li>lockTime chưa qua thời gian khóa</li>
     * </ul>
     *
     * @param user User entity cần kiểm tra
     * @return true nếu đang bị khóa
     */
    private boolean isAccountLocked(User user) {
        if (user.getFailedLoginAttempts() < maxFailedAttempts) {
            return false;
        }
        if (user.getLockTime() == null) {
            return false;
        }
        // Kiểm tra xem thời gian khóa đã hết chưa
        return user.getLockTime().isAfter(LocalDateTime.now().minusMinutes(lockDurationMinutes));
    }

    /**
     * Xử lý khi đăng nhập thất bại: tăng fail count và khóa nếu vượt ngưỡng.
     *
     * @param user User entity đang đăng nhập thất bại
     */
    @Transactional
    protected void handleFailedLoginAttempt(User user) {
        int newFailCount = user.getFailedLoginAttempts() + 1;
        user.setFailedLoginAttempts(newFailCount);

        // Khóa tài khoản nếu vượt ngưỡng
        if (newFailCount >= maxFailedAttempts) {
            user.setLockTime(LocalDateTime.now());
            log.warn("Tài khoản {} bị khóa tạm thời do đăng nhập sai {} lần",
                user.getEmail(), newFailCount);
        }

        userRepository.save(user);
    }
}
