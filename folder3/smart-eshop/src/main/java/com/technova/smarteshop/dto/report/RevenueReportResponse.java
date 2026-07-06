package com.technova.smarteshop.dto.report;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.List;

/**
 * DTO response báo cáo doanh thu ({@code GET /api/v1/admin/reports/revenue}).
 * Chỉ dành cho MANAGER.
 *
 * @author TechNova Development Team
 */
@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RevenueReportResponse {

    /** Tổng doanh thu trong khoảng thời gian */
    private final BigDecimal totalRevenue;

    /** Tổng số đơn hàng thành công */
    private final Long totalOrders;

    /** Số đơn hàng bị hủy */
    private final Long cancelledOrders;

    /** Tỷ lệ hủy đơn (%) */
    private final Double cancellationRate;

    /** Dữ liệu doanh thu theo từng ngày (dùng vẽ Line Chart) */
    private final List<DailyRevenue> chartData;

    /** Top 5 sản phẩm bán chạy nhất */
    private final List<TopProduct> topSellingProducts;

    /**
     * Doanh thu theo ngày.
     */
    @Getter
    @Builder
    public static class DailyRevenue {
        /** Ngày (yyyy-MM-dd) */
        private final String date;
        /** Doanh thu ngày đó */
        private final BigDecimal revenue;
    }

    /**
     * Thông tin sản phẩm bán chạy.
     */
    @Getter
    @Builder
    public static class TopProduct {
        /** ID sản phẩm */
        private final Long productId;
        /** Tên sản phẩm */
        private final String name;
        /** Tổng số lượng đã bán */
        private final Long soldQuantity;
    }
}
