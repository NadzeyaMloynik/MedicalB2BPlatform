package com.uni.product_service.mappers;

import com.uni.product_service.dtos.out.OrderDto;
import com.uni.product_service.dtos.out.OrderItemDto;
import com.uni.product_service.models.Order;
import com.uni.product_service.models.OrderItem;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = {ProductMapper.class, ReceiptMapper.class})
public interface OrderMapper {

    OrderDto toDto(Order order);

    OrderItemDto toOrderItemDto(OrderItem orderItem);
}
