package com.technova.smarteshop.repository;

import com.technova.smarteshop.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository quản lý truy vấn dữ liệu cho {@link Role}.
 *
 * @author TechNova Security Team
 */
@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {

    /**
     * Tìm Role theo tên vai trò (ví dụ: 'CUSTOMER', 'STAFF', 'MANAGER').
     *
     * @param name tên vai trò
     * @return Optional chứa Role nếu tìm thấy
     */
    Optional<Role> findByName(String name);

    /**
     * Kiểm tra xem tên vai trò đã tồn tại hay chưa.
     *
     * @param name tên vai trò
     * @return true nếu đã tồn tại
     */
    boolean existsByName(String name);
}
