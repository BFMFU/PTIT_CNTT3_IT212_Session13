package com.technova.smarteshop.repository;

import com.technova.smarteshop.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository quản lý truy vấn dữ liệu cho {@link Category}.
 *
 * @author TechNova Development Team
 */
@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    /**
     * Tìm danh mục theo slug URL thân thiện.
     * Dùng cho API lọc sản phẩm theo danh mục.
     *
     * @param slug slug của danh mục (ví dụ: "dien-thoai", "laptop")
     * @return Optional chứa Category nếu tìm thấy
     */
    Optional<Category> findBySlug(String slug);

    /**
     * Kiểm tra slug đã tồn tại chưa - dùng khi tạo danh mục mới.
     *
     * @param slug slug cần kiểm tra
     * @return true nếu slug đã tồn tại
     */
    boolean existsBySlug(String slug);

    /**
     * Kiểm tra tên danh mục đã tồn tại chưa.
     *
     * @param name tên danh mục cần kiểm tra
     * @return true nếu tên đã tồn tại
     */
    boolean existsByName(String name);
}
