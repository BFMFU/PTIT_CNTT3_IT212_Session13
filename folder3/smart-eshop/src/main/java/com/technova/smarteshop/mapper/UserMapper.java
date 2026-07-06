package com.technova.smarteshop.mapper;

import com.technova.smarteshop.dto.user.UserResponse;
import com.technova.smarteshop.entity.User;
import org.mapstruct.*;

/**
 * MapStruct Mapper chuyển đổi giữa {@link User} entity và {@link UserResponse} DTO.
 *
 * @author TechNova Development Team
 */
@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface UserMapper {

    /**
     * Chuyển đổi User entity sang UserResponse DTO.
     * Password hash KHÔNG được map vào response (bảo mật).
     *
     * @param user User entity
     * @return UserResponse DTO (không có passwordHash)
     */
    @Mapping(source = "role", target = "role", qualifiedByName = "enumToString")
    @Mapping(source = "status", target = "status", qualifiedByName = "enumToString")
    UserResponse toResponse(User user);

    /**
     * Chuyển enum sang String.
     */
    @Named("enumToString")
    default String enumToString(Object enumValue) {
        return enumValue != null ? enumValue.toString() : null;
    }
}
