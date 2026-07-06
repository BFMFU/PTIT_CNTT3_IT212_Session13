package com.technova.smarteshop.controller;

import com.technova.smarteshop.dto.common.ApiResponse;
import com.technova.smarteshop.dto.common.PagedResponse;
import com.technova.smarteshop.dto.report.RevenueReportResponse;
import com.technova.smarteshop.dto.user.CreateStaffRequest;
import com.technova.smarteshop.dto.user.UpdateStaffRoleRequest;
import com.technova.smarteshop.dto.user.UserResponse;
import com.technova.smarteshop.service.ManagerService;
import com.technova.smarteshop.util.SecurityUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Controller cho các chức năng dành riêng Manager.
 *
 * <p>Bao gồm:
 * <ul>
 *   <li>Quản lý nhân viên và phân quyền</li>
 *   <li>Báo cáo doanh thu</li>
 *   <li>Xuất Excel</li>
 * </ul>
 *
 * @author TechNova Development Team
 */
@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Admin - Manager", description = "Báo cáo và phân quyền (chỉ MANAGER)")
@SecurityRequirement(name = "bearerAuth")
public class ManagerController {

    private final ManagerService managerService;

    // ===== STAFF MANAGEMENT =====

    /**
     * Xem danh sách nhân viên.
     *
     * <p>GET /api/v1/admin/staff?role=WAREHOUSE_STAFF&status=ACTIVE&page=1
     */
    @GetMapping("/staff")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    @Operation(summary = "Danh sách nhân viên", description = "Xem danh sách nhân viên và quản lý")
    public ResponseEntity<PagedResponse<UserResponse>> getStaffList(
        @RequestParam(required = false) String role,
        @RequestParam(required = false) String status,
        @RequestParam(defaultValue = "1") int page,
        @RequestParam(defaultValue = "20") int limit
    ) {
        return ResponseEntity.ok(managerService.getStaffList(role, status, page, limit));
    }

    /**
     * Tạo tài khoản nhân viên mới.
     *
     * <p>POST /api/v1/admin/staff
     */
    @PostMapping("/staff")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    @Operation(summary = "Tạo tài khoản nhân viên", description = "Manager tạo tài khoản mới cho nhân viên")
    public ResponseEntity<ApiResponse<UserResponse>> createStaff(
        @Valid @RequestBody CreateStaffRequest request
    ) {
        log.info("POST /api/v1/admin/staff - email: {}", request.getEmail());
        UserResponse staff = managerService.createStaff(request);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success("Tài khoản nhân viên đã được tạo thành công", staff));
    }

    /**
     * Cập nhật role hoặc status của nhân viên.
     *
     * <p>PUT /api/v1/admin/staff/{id}/role
     *
     * @param id      ID nhân viên cần cập nhật
     * @param request thông tin cập nhật (role, status)
     * @param httpReq HTTP request để lấy IP cho audit log
     */
    @PutMapping("/staff/{id}/role")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    @Operation(summary = "Cập nhật quyền nhân viên", description = "Thay đổi role hoặc khóa/mở khóa tài khoản nhân viên")
    public ResponseEntity<ApiResponse<Void>> updateStaffRole(
        @PathVariable Long id,
        @Valid @RequestBody UpdateStaffRoleRequest request,
        HttpServletRequest httpReq
    ) {
        Long managerId = SecurityUtil.getCurrentUserId();
        String managerIp = getClientIp(httpReq);

        log.info("PUT /api/v1/admin/staff/{}/role - managerId={}", id, managerId);
        managerService.updateStaffRole(id, request, managerId, managerIp);
        return ResponseEntity.ok(ApiResponse.success("Quyền hạn nhân viên đã được cập nhật thành công"));
    }

    // ===== REVENUE REPORTS =====

    /**
     * Xem báo cáo doanh thu theo khoảng thời gian.
     *
     * <p>GET /api/v1/admin/reports/revenue?startDate=2026-07-01&endDate=2026-07-06
     */
    @GetMapping("/reports/revenue")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    @Operation(summary = "Báo cáo doanh thu", description = "Tổng doanh thu, số đơn, top sản phẩm theo khoảng thời gian")
    public ResponseEntity<ApiResponse<RevenueReportResponse>> getRevenueReport(
        @RequestParam(required = false) String startDate,
        @RequestParam(required = false) String endDate
    ) {
        log.debug("GET /api/v1/admin/reports/revenue - {} to {}", startDate, endDate);
        RevenueReportResponse report = managerService.getRevenueReport(startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success(report));
    }

    /**
     * Xuất báo cáo doanh thu ra file Excel.
     *
     * <p>GET /api/v1/admin/reports/revenue/export?startDate=2026-07-01&endDate=2026-07-31
     *
     * @return byte[] file Excel với Content-Disposition header
     */
    @GetMapping("/reports/revenue/export")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    @Operation(summary = "Xuất Excel báo cáo", description = "Tải file Excel chứa báo cáo doanh thu chi tiết")
    public ResponseEntity<byte[]> exportRevenueToExcel(
        @RequestParam(required = false) String startDate,
        @RequestParam(required = false) String endDate
    ) {
        log.info("GET /api/v1/admin/reports/revenue/export - {} to {}", startDate, endDate);
        byte[] excelData = managerService.exportRevenueToExcel(startDate, endDate);

        // Tạo filename với khoảng thời gian
        String filename = String.format("revenue-report-%s-%s.xlsx",
            startDate != null ? startDate : "all",
            endDate != null ? endDate : "now");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
        ));
        headers.setContentDispositionFormData("attachment", filename);
        headers.setContentLength(excelData.length);

        return ResponseEntity.ok()
            .headers(headers)
            .body(excelData);
    }

    // ===== PRIVATE HELPERS =====

    /**
     * Lấy IP thực của client từ request (hỗ trợ sau proxy/load balancer).
     *
     * @param request HTTP request
     * @return IP address string
     */
    private String getClientIp(HttpServletRequest request) {
        // Kiểm tra X-Forwarded-For header (khi đứng sau reverse proxy)
        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (forwardedFor != null && !forwardedFor.isBlank()) {
            return forwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
