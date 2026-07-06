package com.technova.smarteshop.mapper;

import com.technova.smarteshop.dto.order.OrderResponse;
import com.technova.smarteshop.entity.Order;
import com.technova.smarteshop.entity.OrderItem;
import org.mapstruct.*;

import java.util.List;

/**
 * MapStruct Mapper chuyển đổi giữa {@link Order} entity và {@link OrderResponse} DTO.
 *
 * @author TechNova Development Team
 */
@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.IGNORE,
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface OrderMapper {

    /**
     * Chuyển đổi Order entity sang OrderResponse DTO (cho Customer - không có customerInfo).
     *
     * <p><b>⚠️ N+1 Warning:</b> Truy cập {@code order.getOrderItems()} ở đây sẽ trigger
     * lazy load. Đảm bảo dùng @EntityGraph("Order.withItemsAndProducts") trong repository.
     *
     * @param order Order entity
     * @return OrderResponse DTO
     */
    @Mapping(source = "id", target = "orderId")
    @Mapping(source = "status", target = "status", qualifiedByName = "enumToString")
    @Mapping(source = "paymentMethod", target = "paymentMethod", qualifiedByName = "enumToString")
    @Mapping(source = "paymentStatus", target = "paymentStatus", qualifiedByName = "enumToString")
    @Mapping(source = "orderItems", target = "items")
    @Mapping(target = "customer", ignore = true)
    @Mapping(target = "paymentUrl", ignore = true)
    OrderResponse toResponse(Order order);

    /**
     * Chuyển đổi Order entity sang OrderResponse DTO (cho Admin - có customerInfo).
     *
     * @param order Order entity (với user đã được JOIN FETCH)
     * @return OrderResponse DTO với thông tin customer
     */
    @Mapping(source = "id", target = "orderId")
    @Mapping(source = "status", target = "status", qualifiedByName = "enumToString")
    @Mapping(source = "paymentMethod", target = "paymentMethod", qualifiedByName = "enumToString")
    @Mapping(source = "paymentStatus", target = "paymentStatus", qualifiedByName = "enumToString")
    @Mapping(source = "orderItems", target = "items")
    @Mapping(source = "user.id", target = "customer.id")
    @Mapping(source = "user.name", target = "customer.name")
    @Mapping(source = "user.phone", target = "customer.phone")
    @Mapping(source = "user.email", target = "customer.email")
    @Mapping(target = "paymentUrl", ignore = true)
    OrderResponse toAdminResponse(Order order);

    /**
     * Chuyển đổi OrderItem sang OrderItemResponse.
     *
     * @param item OrderItem entity
     * @return OrderItemResponse DTO
     */
    @Mapping(source = "product.name", target = "productName")
    @Mapping(source = "product.id", target = "productId")
    OrderResponse.OrderItemResponse toItemResponse(OrderItem item);

    /**
     * Chuyển List<OrderItem> sang List<OrderItemResponse>.
     *
     * @param items danh sách OrderItem
     * @return danh sách OrderItemResponse
     */
    List<OrderResponse.OrderItemResponse> toItemResponseList(List<OrderItem> items);

    /**
     * Chuyển enum sang String.
     */
    @Named("enumToString")
    default String enumToString(Object enumValue) {
        return enumValue != null ? enumValue.toString() : null;
    }
}
