package com.technova.smarteshop.service.impl;

import com.technova.smarteshop.constant.AppConstants;
import com.technova.smarteshop.dto.common.PagedResponse;
import com.technova.smarteshop.dto.report.RevenueReportResponse;
import com.technova.smarteshop.dto.user.CreateStaffRequest;
import com.technova.smarteshop.dto.user.UpdateStaffRoleRequest;
import com.technova.smarteshop.dto.user.UserResponse;
import com.technova.smarteshop.entity.AuditLog;
import com.technova.smarteshop.entity.User;
import com.technova.smarteshop.entity.enums.ActiveStatus;
import com.technova.smarteshop.entity.enums.OrderStatus;
import com.technova.smarteshop.entity.enums.UserRole;
import com.technova.smarteshop.exception.BadRequestException;
import com.technova.smarteshop.exception.ResourceNotFoundException;
import com.technova.smarteshop.mapper.UserMapper;
import com.technova.smarteshop.repository.AuditLogRepository;
import com.technova.smarteshop.repository.OrderRepository;
import com.technova.smarteshop.repository.UserRepository;
import com.technova.smarteshop.service.ManagerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Implementation của {@link ManagerService}.
 *
 * <p>Xử lý các nghiệp vụ dành riêng cho Manager:
 * <ul>
 *   <li>Quản lý nhân viên và phân quyền (với Audit Log bắt buộc)</li>
 *   <li>Báo cáo doanh thu và xuất Excel</li>
 * </ul>
 *
 * @author TechNova Development Team
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ManagerServiceImpl implements ManagerService {

    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final AuditLogRepository auditLogRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public PagedResponse<UserResponse> getStaffList(String role, String status, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(0, page - 1), size,
            Sort.by(Sort.Direction.DESC, "createdAt"));

        // Parse role filter
        UserRole userRole = null;
        if (StringUtils.hasText(role)) {
            try {
                userRole = UserRole.valueOf(role.toUpperCase());
            } catch (IllegalArgumentException ex) {
                throw new BadRequestException("Role không hợp lệ: " + role);
            }
        }

        // Parse status filter
        ActiveStatus activeStatus = null;
        if (StringUtils.hasText(status)) {
            try {
                activeStatus = ActiveStatus.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException ex) {
                throw new BadRequestException("Status không hợp lệ: " + status);
            }
        }

        Page<User> userPage;
        if (userRole != null) {
            userPage = userRepository.findByRoleAndStatus(userRole, activeStatus, pageable);
        } else {
            userPage = userRepository.findAllStaff(pageable);
        }

        return PagedResponse.from(userPage.map(userMapper::toResponse));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public UserResponse createStaff(CreateStaffRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email '" + request.getEmail() + "' đã được sử dụng");
        }

        UserRole role;
        try {
            role = UserRole.valueOf(request.getRole().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Role không hợp lệ: " + request.getRole());
        }

        User staff = User.builder()
            .name(request.getName())
            .email(request.getEmail())
            .phone(request.getPhone())
            .passwordHash(passwordEncoder.encode(request.getPassword()))
            .address(request.getAddress())
            .role(role)
            .status(ActiveStatus.ACTIVE)
            .failedLoginAttempts(0)
            .build();

        User saved = userRepository.save(staff);
        log.info("Tạo tài khoản nhân viên thành công: id={}, role={}", saved.getId(), role);
        return userMapper.toResponse(saved);
    }

    /**
     * {@inheritDoc}
     *
     * <p><b>Ghi Audit Log bắt buộc</b> theo SRS FR-011:
     * Ghi nhận ai thực hiện, thay đổi tài khoản nào, từ quyền gì sang quyền gì.
     */
    @Override
    @Transactional
    public void updateStaffRole(Long staffId, UpdateStaffRoleRequest request,
                                Long managerId, String managerIp) {
        // Ngăn Manager tự khóa chính mình (SRS UC-05 Exception)
        if (staffId.equals(managerId)) {
            throw new BadRequestException("Bạn không thể tự thay đổi quyền hoặc khóa chính tài khoản của mình");
        }

        User staff = userRepository.findById(staffId)
            .orElseThrow(() -> new ResourceNotFoundException("Nhân viên", "id", staffId));

        User manager = userRepository.findById(managerId)
            .orElseThrow(() -> new ResourceNotFoundException("Manager", "id", managerId));

        // Snapshot dữ liệu cũ để lưu audit log
        Map<String, Object> oldValue = buildUserSnapshot(staff);

        // Cập nhật role nếu được cung cấp
        if (StringUtils.hasText(request.getRole())) {
            try {
                staff.setRole(UserRole.valueOf(request.getRole().toUpperCase()));
            } catch (IllegalArgumentException ex) {
                throw new BadRequestException("Role không hợp lệ: " + request.getRole());
            }
        }

        // Cập nhật status nếu được cung cấp
        if (StringUtils.hasText(request.getStatus())) {
            try {
                staff.setStatus(ActiveStatus.valueOf(request.getStatus().toUpperCase()));
            } catch (IllegalArgumentException ex) {
                throw new BadRequestException("Status không hợp lệ: " + request.getStatus());
            }
        }

        userRepository.save(staff);

        // Snapshot dữ liệu mới sau khi cập nhật
        Map<String, Object> newValue = buildUserSnapshot(staff);

        // Ghi Audit Log bắt buộc (SRS 4.9 Audit)
        AuditLog auditLog = AuditLog.builder()
            .user(manager)
            .action(AppConstants.AUDIT_ACTION_GRANT_PERMISSION)
            .targetTable("users")
            .targetId(staffId)
            .oldValue(oldValue)
            .newValue(newValue)
            .ipAddress(managerIp)
            .build();
        auditLogRepository.save(auditLog);

        log.info("Manager {} đã cập nhật quyền nhân viên {}: {} → {}",
            managerId, staffId, oldValue.get("role"), newValue.get("role"));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public RevenueReportResponse getRevenueReport(String startDate, String endDate) {
        LocalDateTime start = parseToStartOfDay(startDate);
        LocalDateTime end = parseToEndOfDay(endDate);

        // Tổng doanh thu
        BigDecimal totalRevenue = orderRepository.calculateRevenue(start, end);

        // Tổng đơn thành công (DELIVERED + PROCESSING + SHIPPED)
        long totalOrders = orderRepository.countByStatusAndDateRange(OrderStatus.PROCESSING, start, end)
            + orderRepository.countByStatusAndDateRange(OrderStatus.SHIPPED, start, end)
            + orderRepository.countByStatusAndDateRange(OrderStatus.DELIVERED, start, end);

        // Số đơn hủy
        long cancelledOrders = orderRepository.countByStatusAndDateRange(OrderStatus.CANCELLED, start, end);

        // Tỷ lệ hủy đơn
        long totalAllOrders = totalOrders + cancelledOrders;
        double cancellationRate = totalAllOrders > 0
            ? (double) cancelledOrders / totalAllOrders * 100 : 0.0;

        // Dữ liệu chart theo ngày
        List<Object[]> dailyData = orderRepository.getRevenueByDay(start, end);
        List<RevenueReportResponse.DailyRevenue> chartData = new ArrayList<>();
        for (Object[] row : dailyData) {
            chartData.add(RevenueReportResponse.DailyRevenue.builder()
                .date(row[0].toString())
                .revenue((BigDecimal) row[1])
                .build());
        }

        // Top 5 sản phẩm bán chạy
        List<Object[]> topProducts = orderRepository.getRevenueByDay(start, end); // placeholder
        // TODO: gọi productRepository.findTopSellingProducts(start, end, PageRequest.of(0, 5))
        List<RevenueReportResponse.TopProduct> topSellingProducts = new ArrayList<>();

        return RevenueReportResponse.builder()
            .totalRevenue(totalRevenue)
            .totalOrders(totalOrders)
            .cancelledOrders(cancelledOrders)
            .cancellationRate(Math.round(cancellationRate * 100.0) / 100.0)
            .chartData(chartData)
            .topSellingProducts(topSellingProducts)
            .build();
    }

    /**
     * {@inheritDoc}
     *
     * <p>Tạo file Excel (.xlsx) với Apache POI chứa báo cáo doanh thu.
     */
    @Override
    @Transactional(readOnly = true)
    public byte[] exportRevenueToExcel(String startDate, String endDate) {
        RevenueReportResponse report = getRevenueReport(startDate, endDate);

        try (XSSFWorkbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("Báo cáo doanh thu");

            // Style cho header
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            // Dòng 1: Tiêu đề báo cáo
            Row titleRow = sheet.createRow(0);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("BÁO CÁO DOANH THU - SMART E-SHOP");

            // Dòng 2: Khoảng thời gian
            Row periodRow = sheet.createRow(1);
            periodRow.createCell(0).setCellValue("Từ ngày: " + startDate + " đến ngày: " + endDate);

            // Dòng 3: Trống
            sheet.createRow(2);

            // Dòng 4: Tổng quan
            Row summaryHeaderRow = sheet.createRow(3);
            Cell h1 = summaryHeaderRow.createCell(0);
            h1.setCellValue("Tổng doanh thu");
            h1.setCellStyle(headerStyle);
            Cell h2 = summaryHeaderRow.createCell(1);
            h2.setCellValue("Tổng đơn thành công");
            h2.setCellStyle(headerStyle);
            Cell h3 = summaryHeaderRow.createCell(2);
            h3.setCellValue("Số đơn hủy");
            h3.setCellStyle(headerStyle);
            Cell h4 = summaryHeaderRow.createCell(3);
            h4.setCellValue("Tỷ lệ hủy (%)");
            h4.setCellStyle(headerStyle);

            Row summaryDataRow = sheet.createRow(4);
            summaryDataRow.createCell(0).setCellValue(report.getTotalRevenue().doubleValue());
            summaryDataRow.createCell(1).setCellValue(report.getTotalOrders());
            summaryDataRow.createCell(2).setCellValue(report.getCancelledOrders());
            summaryDataRow.createCell(3).setCellValue(report.getCancellationRate());

            // Dòng 6: Trống
            sheet.createRow(5);

            // Dòng 7: Chart data header
            Row chartHeaderRow = sheet.createRow(6);
            Cell ch1 = chartHeaderRow.createCell(0);
            ch1.setCellValue("Ngày");
            ch1.setCellStyle(headerStyle);
            Cell ch2 = chartHeaderRow.createCell(1);
            ch2.setCellValue("Doanh thu");
            ch2.setCellStyle(headerStyle);

            // Dữ liệu chart theo ngày
            int rowNum = 7;
            for (RevenueReportResponse.DailyRevenue daily : report.getChartData()) {
                Row dataRow = sheet.createRow(rowNum++);
                dataRow.createCell(0).setCellValue(daily.getDate());
                dataRow.createCell(1).setCellValue(daily.getRevenue().doubleValue());
            }

            // Auto-size columns
            for (int i = 0; i < 4; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(outputStream);
            log.info("Xuất báo cáo Excel thành công: {} - {}", startDate, endDate);
            return outputStream.toByteArray();

        } catch (IOException ex) {
            log.error("Lỗi khi xuất Excel: {}", ex.getMessage(), ex);
            throw new RuntimeException("Không thể tạo file báo cáo Excel", ex);
        }
    }

    // ===== PRIVATE HELPERS =====

    /**
     * Tạo snapshot JSON của User entity cho Audit Log.
     *
     * @param user User entity
     * @return Map chứa thông tin snapshot
     */
    private Map<String, Object> buildUserSnapshot(User user) {
        Map<String, Object> snapshot = new HashMap<>();
        snapshot.put("id", user.getId());
        snapshot.put("email", user.getEmail());
        snapshot.put("name", user.getName());
        snapshot.put("role", user.getRole().name());
        snapshot.put("status", user.getStatus().name());
        return snapshot;
    }

    /**
     * Parse date string sang LocalDateTime đầu ngày.
     *
     * @param dateStr date string yyyy-MM-dd
     * @return LocalDateTime 00:00:00
     */
    private LocalDateTime parseToStartOfDay(String dateStr) {
        if (!StringUtils.hasText(dateStr)) {
            // Mặc định: đầu tháng hiện tại
            return LocalDate.now().withDayOfMonth(1).atStartOfDay();
        }
        return LocalDate.parse(dateStr, DateTimeFormatter.ISO_LOCAL_DATE).atStartOfDay();
    }

    /**
     * Parse date string sang LocalDateTime cuối ngày.
     *
     * @param dateStr date string yyyy-MM-dd
     * @return LocalDateTime 23:59:59
     */
    private LocalDateTime parseToEndOfDay(String dateStr) {
        if (!StringUtils.hasText(dateStr)) {
            // Mặc định: cuối ngày hôm nay
            return LocalDate.now().atTime(23, 59, 59);
        }
        return LocalDate.parse(dateStr, DateTimeFormatter.ISO_LOCAL_DATE).atTime(23, 59, 59);
    }
}
