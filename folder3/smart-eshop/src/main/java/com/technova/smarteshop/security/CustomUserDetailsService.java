package com.technova.smarteshop.security;

import com.technova.smarteshop.entity.User;
import com.technova.smarteshop.entity.enums.ActiveStatus;
import com.technova.smarteshop.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementation của Spring Security {@link UserDetailsService}.
 *
 * <p>Được Spring Security gọi để load thông tin người dùng từ DB
 * trong quá trình xác thực (Authentication).
 *
 * <p><b>Constructor Injection (SOLID - DIP):</b> Inject qua constructor thay vì @Autowired,
 * giúp dễ test và đảm bảo dependency không null.
 *
 * @author TechNova Development Team
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CustomUserDetailsService implements UserDetailsService {

    /** Repository để truy vấn User từ database */
    private final UserRepository userRepository;

    /**
     * Load UserDetails theo email (Spring Security dùng "username" = email trong context này).
     *
     * <p>Được gọi trong quá trình xác thực JWT Token.
     *
     * @param email email người dùng cần load
     * @return UserDetails chứa thông tin bảo mật của người dùng
     * @throws UsernameNotFoundException nếu email không tồn tại trong DB
     */
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        log.debug("Loading user by email: {}", email);

        // Tìm user trong DB, ném exception nếu không tìm thấy
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> {
                log.warn("User not found with email: {}", email);
                return new UsernameNotFoundException("Không tìm thấy người dùng với email: " + email);
            });

        // Wrap User entity vào UserPrincipal (implements UserDetails)
        return UserPrincipal.create(user);
    }

    /**
     * Load UserDetails theo ID - dùng sau khi xác thực JWT để refresh context.
     *
     * @param userId ID người dùng
     * @return UserDetails
     * @throws UsernameNotFoundException nếu ID không tồn tại
     */
    @Transactional(readOnly = true)
    public UserDetails loadUserById(Long userId) {
        log.debug("Loading user by ID: {}", userId);

        User user = userRepository.findById(userId)
            .orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy người dùng với ID: " + userId));

        return UserPrincipal.create(user);
    }
}
