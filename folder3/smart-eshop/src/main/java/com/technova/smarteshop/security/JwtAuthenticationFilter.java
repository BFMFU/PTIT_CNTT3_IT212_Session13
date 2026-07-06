package com.technova.smarteshop.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * JWT Authentication Filter - Chặn mọi request và xác thực JWT Token.
 *
 * <p>Extends {@link OncePerRequestFilter} đảm bảo filter chỉ chạy 1 lần
 * cho mỗi HTTP request (tránh double-execution trong redirect scenarios).
 *
 * <p><b>Luồng xử lý:</b>
 * <ol>
 *   <li>Đọc JWT từ Authorization header (Bearer token)</li>
 *   <li>Validate format và chữ ký của JWT</li>
 *   <li>Load UserDetails từ DB</li>
 *   <li>Kiểm tra token hợp lệ với UserDetails</li>
 *   <li>Set Authentication vào SecurityContext</li>
 * </ol>
 *
 * @author TechNova Development Team
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    /** Provider xử lý JWT operations */
    private final JwtTokenProvider jwtTokenProvider;

    /** Service load UserDetails từ DB */
    private final CustomUserDetailsService userDetailsService;

    /**
     * Interceptor chính - xử lý mọi HTTP request đi qua.
     *
     * @param request     HTTP request
     * @param response    HTTP response
     * @param filterChain chuỗi filter tiếp theo
     */
    @Override
    protected void doFilterInternal(
        HttpServletRequest request,
        HttpServletResponse response,
        FilterChain filterChain
    ) throws ServletException, IOException {

        try {
            // Bước 1: Trích xuất JWT từ Authorization header
            String jwt = extractJwtFromRequest(request);

            // Bước 2: Kiểm tra token tồn tại và format hợp lệ
            if (StringUtils.hasText(jwt) && jwtTokenProvider.validateTokenFormat(jwt)) {

                // Bước 3: Trích xuất email từ JWT
                String email = jwtTokenProvider.extractEmail(jwt);

                // Bước 4: Chỉ set Authentication nếu chưa có trong SecurityContext
                // (tránh override authentication đã được set bởi method khác)
                if (StringUtils.hasText(email) && SecurityContextHolder.getContext().getAuthentication() == null) {

                    // Bước 5: Load UserDetails từ DB để lấy quyền hạn mới nhất
                    UserPrincipal userPrincipal = (UserPrincipal) userDetailsService.loadUserByUsername(email);

                    // Bước 6: Xác thực token với UserPrincipal
                    if (jwtTokenProvider.validateToken(jwt, userPrincipal)) {
                        // Bước 7: Tạo Authentication object và set vào SecurityContext
                        UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(
                                userPrincipal,
                                null, // Credentials = null sau khi xác thực JWT
                                userPrincipal.getAuthorities()
                            );

                        authentication.setDetails(
                            new WebAuthenticationDetailsSource().buildDetails(request)
                        );

                        SecurityContextHolder.getContext().setAuthentication(authentication);
                        log.debug("Set authentication for user: {}", email);
                    }
                }
            }
        } catch (Exception ex) {
            // Log warning nhưng không throw exception - để filter chain tiếp tục
            // Spring Security sẽ xử lý unauthorized request sau đó
            log.warn("JWT Authentication failed for request [{}]: {}",
                request.getRequestURI(), ex.getMessage());
        }

        // Bước 8: Tiếp tục chuỗi filter
        filterChain.doFilter(request, response);
    }

    /**
     * Trích xuất JWT từ Authorization header của HTTP request.
     *
     * <p>Định dạng header chuẩn: {@code Authorization: Bearer <token>}
     *
     * @param request HTTP request
     * @return JWT string hoặc null nếu không có/không đúng format
     */
    private String extractJwtFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");

        // Kiểm tra header tồn tại và bắt đầu bằng "Bearer "
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7); // Bỏ "Bearer " prefix (7 ký tự)
        }

        return null;
    }
}
