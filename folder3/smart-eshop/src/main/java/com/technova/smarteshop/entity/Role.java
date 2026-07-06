package com.technova.smarteshop.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Thực thể biểu diễn vai trò (Role) của người dùng trong hệ thống (RBAC).
 * Ví dụ: CUSTOMER, STAFF, MANAGER.
 *
 * @author TechNova Security Team
 */
@Entity
@Table(name = "roles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 50)
    private String name;

    @Column(length = 255)
    private String description;
}
