package com.technova.smarteshop.dto.user;

import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

/**
 * DTO cho request cập nhật role/status của nhân viên.
 * {@code PUT /api/v1/admin/staff/:id/role}
 *
 * @author TechNova Development Team
 */
@Getter
@Setter
public class UpdateStaffRoleRequest {

    /**
     * Vai trò mới (null = không thay đổi role).
     */
    @Pattern(
        regexp = "^(WAREHOUSE_STAFF|MANAGER)$",
        message = "Vai trò phải là WAREHOUSE_STAFF hoặc MANAGER"
    )
    private String role;

    /**
     * Trạng thái mới (null = không thay đổi status).
     */
    @Pattern(
        regexp = "^(ACTIVE|INACTIVE)$",
        message = "Trạng thái phải là ACTIVE hoặc INACTIVE"
    )
    private String status;
}
