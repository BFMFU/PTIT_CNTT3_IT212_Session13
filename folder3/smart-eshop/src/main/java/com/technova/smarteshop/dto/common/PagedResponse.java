package com.technova.smarteshop.dto.common;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * Response Wrapper chuẩn cho các API có phân trang.
 *
 * <p>Format JSON:
 * <pre>
 * {
 *   "success": true,
 *   "meta": {
 *     "currentPage": 1,
 *     "totalPages": 5,
 *     "totalItems": 95,
 *     "pageSize": 20
 *   },
 *   "data": [ ... ]
 * }
 * </pre>
 *
 * @param <T> kiểu dữ liệu của từng phần tử trong danh sách
 * @author TechNova Development Team
 */
@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PagedResponse<T> {

    /** Trạng thái xử lý */
    private final boolean success;

    /** Metadata phân trang */
    private final PaginationMeta meta;

    /** Danh sách dữ liệu của trang hiện tại */
    private final List<T> data;

    /**
     * Metadata thông tin phân trang.
     */
    @Getter
    @Builder
    public static class PaginationMeta {
        /** Trang hiện tại (bắt đầu từ 1 - UI-friendly) */
        private final int currentPage;
        /** Tổng số trang */
        private final int totalPages;
        /** Tổng số bản ghi */
        private final long totalItems;
        /** Số bản ghi mỗi trang */
        private final int pageSize;
    }

    /**
     * Tạo PagedResponse từ Spring Data Page object.
     *
     * @param page Spring Data Page object
     * @param <T>  kiểu dữ liệu
     * @return PagedResponse chuẩn
     */
    public static <T> PagedResponse<T> from(Page<T> page) {
        return PagedResponse.<T>builder()
            .success(true)
            .meta(PaginationMeta.builder()
                .currentPage(page.getNumber() + 1) // Convert từ 0-indexed sang 1-indexed
                .totalPages(page.getTotalPages())
                .totalItems(page.getTotalElements())
                .pageSize(page.getSize())
                .build())
            .data(page.getContent())
            .build();
    }
}
