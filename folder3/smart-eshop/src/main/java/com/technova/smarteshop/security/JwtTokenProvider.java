package com.technova.smarteshop.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Utility Component xử lý toàn bộ logic liên quan đến JWT Token.
 *
 * <p>Chức năng:
 * <ul>
 *   <li>Sinh JWT Access Token và Refresh Token</li>
 *   <li>Xác thực và parse JWT</li>
 *   <li>Trích xuất thông tin từ JWT claims</li>
 * </ul>
 *
 * <p><b>Thuật toán:</b> HS256 (HMAC-SHA256) với secret key 256-bit.
 * Đủ bảo mật cho môi trường production với proper secret management.
 *
 * @author TechNova Development Team
 */
@Component
@Slf4j
public class JwtTokenProvider {

    /** Secret key để ký JWT (đọc từ application.yml) */
    @Value("${app.jwt.secret}")
    private String jwtSecret;

    /** Thời hạn Access Token (ms) - mặc định 1 giờ */
    @Value("${app.jwt.expiration-ms}")
    private long jwtExpirationMs;

    /** Thời hạn Refresh Token (ms) - mặc định 7 ngày */
    @Value("${app.jwt.refresh-expiration-ms}")
    private long refreshTokenExpirationMs;

    /**
     * Sinh JWT Access Token cho người dùng đã đăng nhập.
     *
     * <p>Claims bao gồm:
     * <ul>
     *   <li>subject: email người dùng</li>
     *   <li>userId: ID người dùng</li>
     *   <li>role: vai trò (CUSTOMER, WAREHOUSE_STAFF, MANAGER...)</li>
     * </ul>
     *
     * @param userPrincipal thông tin người dùng đã xác thực
     * @return JWT Access Token string
     */
    public String generateAccessToken(UserPrincipal userPrincipal) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userPrincipal.getId());
        claims.put("role", userPrincipal.getRole());

        return buildToken(claims, userPrincipal.getEmail(), jwtExpirationMs);
    }

    /**
     * Sinh Refresh Token - chỉ chứa subject (email), không có claims thêm.
     *
     * @param email email người dùng
     * @return Refresh Token string
     */
    public String generateRefreshToken(String email) {
        return buildToken(new HashMap<>(), email, refreshTokenExpirationMs);
    }

    /**
     * Trích xuất email (subject) từ JWT token.
     *
     * @param token JWT token string
     * @return email của người dùng
     */
    public String extractEmail(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    /**
     * Trích xuất userId từ JWT Access Token.
     *
     * @param token JWT token string
     * @return userId
     */
    public Long extractUserId(String token) {
        Claims claims = extractAllClaims(token);
        return claims.get("userId", Long.class);
    }

    /**
     * Trích xuất role từ JWT Access Token.
     *
     * @param token JWT token string
     * @return role name
     */
    public String extractRole(String token) {
        Claims claims = extractAllClaims(token);
        return claims.get("role", String.class);
    }

    /**
     * Kiểm tra JWT token có hợp lệ không.
     *
     * <p>Kiểm tra:
     * <ul>
     *   <li>Chữ ký hợp lệ</li>
     *   <li>Token chưa hết hạn</li>
     *   <li>Token không bị malformed</li>
     *   <li>Subject (email) khớp với UserDetails</li>
     * </ul>
     *
     * @param token         JWT token cần xác thực
     * @param userPrincipal thông tin người dùng để so khớp
     * @return true nếu token hợp lệ
     */
    public boolean validateToken(String token, UserPrincipal userPrincipal) {
        try {
            String email = extractEmail(token);
            return email.equals(userPrincipal.getEmail()) && !isTokenExpired(token);
        } catch (JwtException | IllegalArgumentException ex) {
            log.warn("JWT validation failed: {}", ex.getMessage());
            return false;
        }
    }

    /**
     * Kiểm tra JWT token có hợp lệ về mặt format và chữ ký không.
     * (Không cần UserPrincipal - dùng ở JWT Filter)
     *
     * @param token JWT token string
     * @return true nếu token parse được và chữ ký hợp lệ
     */
    public boolean validateTokenFormat(String token) {
        try {
            Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token);
            return true;
        } catch (ExpiredJwtException ex) {
            log.warn("JWT Token đã hết hạn: {}", ex.getMessage());
        } catch (UnsupportedJwtException ex) {
            log.warn("JWT Token không được hỗ trợ: {}", ex.getMessage());
        } catch (MalformedJwtException ex) {
            log.warn("JWT Token không đúng định dạng: {}", ex.getMessage());
        } catch (SecurityException ex) {
            log.warn("Chữ ký JWT không hợp lệ: {}", ex.getMessage());
        } catch (IllegalArgumentException ex) {
            log.warn("JWT Claims string rỗng: {}", ex.getMessage());
        }
        return false;
    }

    // ===== PRIVATE HELPER METHODS =====

    /**
     * Build JWT token với claims, subject và thời hạn.
     *
     * @param extraClaims claims bổ sung
     * @param subject     subject của token (email)
     * @param expiration  thời hạn (ms)
     * @return JWT string
     */
    private String buildToken(Map<String, Object> extraClaims, String subject, long expiration) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expiration);

        return Jwts.builder()
            .claims(extraClaims)
            .subject(subject)
            .issuedAt(now)
            .expiration(expiryDate)
            .signWith(getSigningKey())
            .compact();
    }

    /**
     * Trích xuất một claim từ token sử dụng Function resolver.
     *
     * @param token          JWT token
     * @param claimsResolver function để extract claim cụ thể
     * @param <T>            kiểu dữ liệu của claim
     * @return giá trị của claim
     */
    private <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    /**
     * Parse và trích xuất tất cả claims từ JWT token.
     *
     * @param token JWT token
     * @return Claims object
     */
    private Claims extractAllClaims(String token) {
        return Jwts.parser()
            .verifyWith(getSigningKey())
            .build()
            .parseSignedClaims(token)
            .getPayload();
    }

    /**
     * Kiểm tra token đã hết hạn chưa.
     *
     * @param token JWT token
     * @return true nếu đã hết hạn
     */
    private boolean isTokenExpired(String token) {
        return extractClaim(token, Claims::getExpiration).before(new Date());
    }

    /**
     * Tạo SecretKey từ base64-encoded secret string.
     *
     * @return SecretKey để ký và xác thực JWT
     */
    private SecretKey getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(jwtSecret);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
