package com.technova.smarteshop.mapper;

import com.technova.smarteshop.dto.product.ProductResponse;
import com.technova.smarteshop.entity.Product;
import org.mapstruct.*;

/**
 * MapStruct Mapper chuyển đổi giữa {@link Product} entity và {@link ProductResponse} DTO.
 *
 * <p><b>Cấu hình quan trọng:</b>
 * <ul>
 *   <li>{@code componentModel = "spring"}: Tạo bean Spring để inject qua DI</li>
 *   <li>{@code unmappedTargetPolicy = IGNORE}: Bỏ qua các field không match</li>
 *   <li>{@code nullValuePropertyMappingStrategy = IGNORE}: Khi update partial, bỏ qua null source</li>
 * </ul>
 *
 * @author TechNova Development Team
 */
@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.IGNORE,
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface ProductMapper {

    /**
     * Chuyển đổi {@link Product} entity sang {@link ProductResponse} DTO.
     *
     * <p><b>⚠️ N+1 Warning:</b> Truy cập {@code product.getCategory()} ở đây sẽ trigger
     * lazy load nếu category chưa được JOIN FETCH. Đảm bảo ProductRepository
     * đã dùng @EntityGraph trước khi gọi mapper này.
     *
     * @param product Product entity (với category đã được load)
     * @return ProductResponse DTO
     */
    @Mapping(source = "category.name", target = "category")
    @Mapping(source = "category.id", target = "categoryId")
    @Mapping(source = "status", target = "status", qualifiedByName = "statusToString")
    ProductResponse toResponse(Product product);

    /**
     * Chuyển enum ActiveStatus thành String.
     *
     * @param status ActiveStatus enum
     * @return String tên của enum
     */
    @Named("statusToString")
    default String statusToString(Object status) {
        return status != null ? status.toString() : null;
    }
}
