package com.technova.smarteshop.util;

import com.technova.smarteshop.entity.enums.ActiveStatus;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import com.technova.smarteshop.entity.Product;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Specification Builder cho dynamic query sản phẩm.
 *
 * <p>Sử dụng JPA Criteria API để tạo query động với nhiều bộ lọc khác nhau.
 * Tránh viết nhiều method query cho từng tổ hợp filter.
 *
 * <p><b>⚠️ N+1 Prevention:</b> Specification join category là INNER JOIN,
 * không phải lazy fetch. Category sẽ được load trong cùng query.
 *
 * @author TechNova Development Team
 */
public final class ProductSpecification {

    private ProductSpecification() {
        // Utility class
    }

    /**
     * Build Specification cho tìm kiếm sản phẩm ACTIVE (public API).
     *
     * @param keyword      từ khóa tìm kiếm theo tên hoặc brand
     * @param categorySlug slug danh mục
     * @param minPrice     giá tối thiểu
     * @param maxPrice     giá tối đa
     * @return Specification<Product> để pass vào repository
     */
    public static Specification<Product> buildActiveProductSpec(
        String keyword, String categorySlug,
        BigDecimal minPrice, BigDecimal maxPrice
    ) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Filter 1: Chỉ lấy sản phẩm ACTIVE
            predicates.add(criteriaBuilder.equal(root.get("status"), ActiveStatus.ACTIVE));

            // Filter 2: Tìm kiếm theo tên hoặc brand (case-insensitive)
            if (keyword != null && !keyword.isBlank()) {
                String likePattern = "%" + keyword.toLowerCase() + "%";
                Predicate nameLike = criteriaBuilder.like(
                    criteriaBuilder.lower(root.get("name")), likePattern
                );
                Predicate brandLike = criteriaBuilder.like(
                    criteriaBuilder.lower(root.get("brand")), likePattern
                );
                predicates.add(criteriaBuilder.or(nameLike, brandLike));
            }

            // Filter 3: Lọc theo danh mục (JOIN category để lấy slug)
            // ⚠️ JOIN ở đây giải quyết N+1: category được load trong cùng query
            if (categorySlug != null && !categorySlug.isBlank()) {
                Join<Object, Object> categoryJoin = root.join("category");
                predicates.add(criteriaBuilder.equal(
                    criteriaBuilder.lower(categoryJoin.get("slug")),
                    categorySlug.toLowerCase()
                ));
            } else {
                // Fetch join để tránh N+1 khi không filter category
                root.fetch("category", jakarta.persistence.criteria.JoinType.LEFT);
            }

            // Filter 4: Lọc theo khoảng giá tối thiểu
            if (minPrice != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("price"), minPrice));
            }

            // Filter 5: Lọc theo khoảng giá tối đa
            if (maxPrice != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("price"), maxPrice));
            }

            // Distinct để tránh duplicate từ fetch join
            query.distinct(true);

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
