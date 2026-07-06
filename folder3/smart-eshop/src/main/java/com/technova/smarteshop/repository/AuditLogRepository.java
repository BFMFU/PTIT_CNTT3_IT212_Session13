package com.technova.smarteshop.repository;

import com.technova.smarteshop.entity.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Repository quản lý truy vấn cho {@link AuditLog}.
 *
 * @author TechNova Development Team
 */
@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    /**
     * Lấy audit logs theo userId với phân trang.
     *
     * @param userId   ID của người dùng
     * @param pageable phân trang
     * @return Page audit logs
     */
    @Query("SELECT a FROM AuditLog a WHERE a.user.id = :userId ORDER BY a.createdAt DESC")
    Page<AuditLog> findByUserIdOrderByCreatedAtDesc(@Param("userId") Long userId, Pageable pageable);

    /**
     * Lấy audit logs theo action type với phân trang.
     *
     * @param action   loại hành động
     * @param pageable phân trang
     * @return Page audit logs
     */
    Page<AuditLog> findByActionOrderByCreatedAtDesc(String action, Pageable pageable);
}
