package com.technova.smarteshop.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * Base Entity Abstract - Kế thừa cho tất cả các Entity trong hệ thống.
 *
 * <p>Cung cấp các trường audit chung:
 * <ul>
 *   <li>{@code createdAt}: Thời điểm tạo bản ghi - tự động gán bởi Spring Data JPA Auditing</li>
 *   <li>{@code updatedAt}: Thời điểm cập nhật gần nhất - tự động cập nhật</li>
 * </ul>
 *
 * <p><b>Lý do dùng @MappedSuperclass:</b> Không tạo bảng riêng, chỉ map các field
 * sang các bảng của class con. Tránh lặp code (DRY principle).
 *
 * @author TechNova Development Team
 */
@Getter
@Setter
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class BaseEntity {

    /**
     * Thời điểm tạo bản ghi - không cho phép update sau khi tạo.
     */
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Thời điểm cập nhật gần nhất - tự động cập nhật mỗi khi entity thay đổi.
     */
    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
