package com.technova.smarteshop.service;

import com.technova.smarteshop.dto.common.PagedResponse;
import com.technova.smarteshop.dto.report.RevenueReportResponse;
import com.technova.smarteshop.dto.user.CreateStaffRequest;
import com.technova.smarteshop.dto.user.UpdateStaffRoleRequest;
import com.technova.smarteshop.dto.user.UserResponse;

/**
 * Service interface cho các chức năng dành riêng Manager.
 *
 * @author TechNova Development Team
 */
public interface ManagerService {

    /**
     * Xem danh sách nhân viên.
     *
     * @param role   lọc theo role (null = tất cả)
     * @param status lọc theo status (null = tất cả)
     * @param page   trang
     * @param size   kích thước trang
     * @return PagedResponse danh sách nhân viên
     */
    PagedResponse<UserResponse> getStaffList(String role, String status, int page, int size);

    /**
     * Tạo tài khoản nhân viên mới.
     *
     * @param request thông tin nhân viên
     * @return UserResponse nhân viên vừa tạo
     */
    UserResponse createStaff(CreateStaffRequest request);

    /**
     * Cập nhật role hoặc status của nhân viên.
     *
     * @param staffId    ID nhân viên cần cập nhật
     * @param request    thông tin cập nhật
     * @param managerId  ID Manager đang thực hiện (để kiểm tra self-lock)
     * @param managerIp  IP của Manager (cho audit log)
     */
    void updateStaffRole(Long staffId, UpdateStaffRoleRequest request, Long managerId, String managerIp);

    /**
     * Lấy báo cáo doanh thu theo khoảng thời gian.
     *
     * @param startDate ngày bắt đầu (yyyy-MM-dd)
     * @param endDate   ngày kết thúc (yyyy-MM-dd)
     * @return RevenueReportResponse chứa tổng doanh thu, chart data và top products
     */
    RevenueReportResponse getRevenueReport(String startDate, String endDate);

    /**
     * Xuất báo cáo doanh thu ra file Excel.
     *
     * @param startDate ngày bắt đầu
     * @param endDate   ngày kết thúc
     * @return byte[] nội dung file Excel
     */
    byte[] exportRevenueToExcel(String startDate, String endDate);
}
