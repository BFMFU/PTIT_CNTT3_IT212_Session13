package com.technova.smarteshop.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Custom Authentication Entry Point xử lý lỗi 401 Unauthorized.
 * Trả về định dạng JSON đúng chuẩn theo yêu cầu bảo mật:
 * <pre>
 * {
 *     "timestamp": "2026-07-06T05:41:00Z",
 *     "status": 401,
 *     "error": "Unauthorized",
 *     "message": "Không thể truy cập. Vui lòng xác thực tài khoản.",
 *     "path": "/api/v1/admin/products"
 * }
 * </pre>
 *
 * @author TechNova Security Team
 */
@Component
@Slf4j
public class CustomAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException, ServletException {
        log.warn("Lỗi chưa xác thực (401 Unauthorized) tại URL: {} - Lý do: {}",
            request.getRequestURI(), authException.getMessage());

        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", Instant.now().toString());
        body.put("status", HttpServletResponse.SC_UNAUTHORIZED);
        body.put("error", "Unauthorized");
        body.put("message", authException.getMessage() != null ? authException.getMessage() : "Yêu cầu xác thực JWT hợp lệ");
        body.put("path", request.getRequestURI());

        objectMapper.writeValue(response.getOutputStream(), body);
    }
}
