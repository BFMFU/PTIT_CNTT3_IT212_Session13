package com.technova.smarteshop.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * JPA Configuration - Kích hoạt các tính năng nâng cao của Spring Data JPA.
 *
 * <p><b>@EnableJpaAuditing:</b> Kích hoạt tự động điền {@code createdAt} và {@code updatedAt}
 * trong {@link com.technova.smarteshop.entity.BaseEntity} thông qua
 * {@code @CreatedDate} và {@code @LastModifiedDate}.
 *
 * @author TechNova Development Team
 */
@Configuration
@EnableJpaAuditing
@EnableJpaRepositories(basePackages = "com.technova.smarteshop.repository")
public class JpaConfig {
    // Spring Data JPA tự động cấu hình, không cần bean thêm
}
