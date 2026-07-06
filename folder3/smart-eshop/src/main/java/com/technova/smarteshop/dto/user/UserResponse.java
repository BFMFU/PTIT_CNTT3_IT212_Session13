package com.technova.smarteshop.dto.user;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * DTO response thông tin người dùng/nhân viên.
 *
 * @author TechNova Development Team
 */
@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserResponse {

    private final Long id;
    private final String name;
    private final String email;
    private final String phone;
    private final String address;
    private final String role;
    private final String status;
    private final LocalDateTime createdAt;
}
