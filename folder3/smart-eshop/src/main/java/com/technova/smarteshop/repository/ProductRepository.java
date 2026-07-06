package com.technova.smarteshop.repository;

import com.technova.smarteshop.entity.Product;
import com.technova.smarteshop.entity.enums.ActiveStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;

/**
 * Repository quản lý truy vấn dữ liệu cho {@link Product}.
 *
 * <p>Extends {@link JpaSpecificationExecutor} để hỗ trợ Specification API
 * cho các query động (filter theo nhiều tiêu chí khác nhau).
 *
 * <p><b>N+1 Prevention:</b>
 * <ul>
 *   <li>Dùng {@code @EntityGraph} để JOIN FETCH category khi cần</li>
 *   <li>Dùng {@code @Lock(PESSIMISTIC_WRITE)} khi trừ tồn kho để tránh over-selling</li>
 * </ul>
 *
 * @author TechNova Development Team
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {

    /**
     * Tìm sản phẩm ACTIVE theo slug, JOIN FETCH category để tránh N+1.
     *
     * <p><b>⚠️ N+1 đã được giải quyết:</b> Dùng @EntityGraph để tự động
     * JOIN FETCH category trong cùng một SQL query.
     *
     * @param slug   slug sản phẩm
     * @param status trạng thái cần lọc (ACTIVE)
     * @return Optional chứa Product với category đã được load
     */
    @EntityGraph(attributePaths = {"category"})
    Optional<Product> findBySlugAndStatus(String slug, ActiveStatus status);

    /**
     * Tìm sản phẩm theo slug bất kể trạng thái (cho admin).
     *
     * @param slug slug sản phẩm
     * @return Optional chứa Product
     */
    @EntityGraph(attributePaths = {"category"})
    Optional<Product> findBySlug(String slug);

    /**
     * Kiểm tra slug đã tồn tại chưa - dùng khi tạo sản phẩm mới.
     *
     * @param slug slug cần kiểm tra
     * @return true nếu đã tồn tại
     */
    boolean existsBySlug(String slug);

    /**
     * Tìm sản phẩm có tồn kho thấp (dưới ngưỡng cảnh báo).
     * Dùng cho nhân viên kho theo dõi hàng cần nhập thêm.
     *
     * @param threshold ngưỡng tồn kho thấp (mặc định 5)
     * @param status    trạng thái sản phẩm (ACTIVE)
     * @param pageable  phân trang
     * @return Page sản phẩm có tồn kho thấp
     */
    @EntityGraph(attributePaths = {"category"})
    @Query("SELECT p FROM Product p WHERE p.stockQuantity < :threshold AND p.status = :status")
    Page<Product> findLowStockProducts(
        @Param("threshold") int threshold,
        @Param("status") ActiveStatus status,
        Pageable pageable
    );

    /**
     * Lấy Product với PESSIMISTIC WRITE LOCK để tránh over-selling khi đặt hàng.
     *
     * <p><b>Giải thích:</b> Khi 2 user cùng lúc mua sản phẩm còn 1 cái,
     * Row Lock đảm bảo chỉ 1 transaction thành công, tránh bán âm tồn kho.
     * Lock tự động giải phóng khi transaction commit/rollback.
     *
     * @param id ID sản phẩm cần lock
     * @return Optional chứa Product đang bị lock
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Product p WHERE p.id = :id")
    Optional<Product> findByIdWithPessimisticLock(@Param("id") Long id);

    /**
     * Lấy danh sách sản phẩm bán chạy nhất theo khoảng thời gian.
     * Dùng cho báo cáo doanh thu của Manager.
     *
     * @param startDate ngày bắt đầu
     * @param endDate   ngày kết thúc
     * @param pageable  phân trang (lấy top N)
     * @return List của Object[] chứa [productId, productName, totalSold]
     */
    @Query("""
        SELECT p.id, p.name, SUM(oi.quantity) as totalSold
        FROM OrderItem oi
        JOIN oi.product p
        JOIN oi.order o
        WHERE o.createdAt BETWEEN :startDate AND :endDate
          AND o.status IN ('DELIVERED', 'PROCESSING', 'SHIPPED')
        GROUP BY p.id, p.name
        ORDER BY totalSold DESC
        """)
    List<Object[]> findTopSellingProducts(
        @Param("startDate") java.time.LocalDateTime startDate,
        @Param("endDate") java.time.LocalDateTime endDate,
        Pageable pageable
    );

    /**
     * Lấy danh sách tất cả sản phẩm (cả INACTIVE) cho admin, JOIN FETCH category.
     *
     * @param status   trạng thái cần lọc (null = tất cả)
     * @param keyword  từ khóa tìm kiếm theo tên hoặc brand (null = không lọc)
     * @param pageable phân trang
     * @return Page sản phẩm
     */
    @EntityGraph(attributePaths = {"category"})
    @Query("""
        SELECT p FROM Product p
        WHERE (:status IS NULL OR p.status = :status)
          AND (:keyword IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(p.brand) LIKE LOWER(CONCAT('%', :keyword, '%')))
        """)
    Page<Product> findAllForAdmin(
        @Param("status") ActiveStatus status,
        @Param("keyword") String keyword,
        Pageable pageable
    );
}
