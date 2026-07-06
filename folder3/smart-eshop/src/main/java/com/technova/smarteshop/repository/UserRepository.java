package com.technova.smarteshop.repository;

import com.technova.smarteshop.entity.User;
import com.technova.smarteshop.entity.enums.ActiveStatus;
import com.technova.smarteshop.entity.enums.UserRole;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository quản lý truy vấn dữ liệu cho {@link User}.
 *
 * <p><b>N+1 Prevention:</b> Sử dụng {@code @EntityGraph} để chỉ định rõ
 * những associations nào sẽ được JOIN FETCH trong từng query cụ thể,
 * tránh hiện tượng N+1 query khi truy cập lazy-loaded collections.
 *
 * @author TechNova Development Team
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Tìm User theo email - dùng trong đăng nhập và kiểm tra email trùng.
     * JOIN FETCH role để tránh N+1.
     *
     * @param email địa chỉ email cần tìm
     * @return Optional chứa User nếu tồn tại
     */
    @EntityGraph(attributePaths = {"role"})
    Optional<User> findByEmail(String email);

    /**
     * Kiểm tra email đã được đăng ký chưa - dùng khi đăng ký tài khoản mới.
     *
     * @param email địa chỉ email cần kiểm tra
     * @return true nếu email đã tồn tại
     */
    boolean existsByEmail(String email);

    /**
     * Tìm User theo email và trạng thái - dùng để kiểm tra tài khoản ACTIVE.
     *
     * @param email  email cần tìm
     * @param status trạng thái cần lọc
     * @return Optional chứa User nếu tìm thấy
     */
    @EntityGraph(attributePaths = {"role"})
    Optional<User> findByEmailAndStatus(String email, ActiveStatus status);

    /**
     * Lấy danh sách nhân viên theo role name phân trang.
     * Dùng cho Manager xem danh sách nhân viên.
     *
     * @param roleName tên vai trò cần lọc (ví dụ: 'STAFF')
     * @param status   trạng thái cần lọc (nullable)
     * @param pageable thông tin phân trang
     * @return Page chứa danh sách user
     */
    @EntityGraph(attributePaths = {"role"})
    @Query("SELECT u FROM User u WHERE u.role.name = :roleName AND (:status IS NULL OR u.status = :status)")
    Page<User> findByRoleNameAndStatus(
        @Param("roleName") String roleName,
        @Param("status") ActiveStatus status,
        Pageable pageable
    );

    /**
     * Tìm nhân viên có vai trò khác CUSTOMER.
     *
     * @param pageable phân trang
     * @return Page danh sách nhân viên
     */
    @EntityGraph(attributePaths = {"role"})
    @Query("SELECT u FROM User u WHERE u.role.name <> 'CUSTOMER'")
    Page<User> findAllStaff(Pageable pageable);

    /**
     * Reset số lần đăng nhập sai về 0 sau khi đăng nhập thành công.
     *
     * @param userId ID của user cần reset
     */
    @Modifying
    @Query("UPDATE User u SET u.failedLoginAttempts = 0, u.lockTime = null WHERE u.id = :userId")
    void resetFailedLoginAttempts(@Param("userId") Long userId);

    /**
     * Tăng số lần đăng nhập sai lên 1.
     *
     * @param email email của user
     */
    @Modifying
    @Query("UPDATE User u SET u.failedLoginAttempts = u.failedLoginAttempts + 1 WHERE u.email = :email")
    void incrementFailedLoginAttempts(@Param("email") String email);
}
