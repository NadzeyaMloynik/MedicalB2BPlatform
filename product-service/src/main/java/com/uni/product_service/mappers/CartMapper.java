package com.uni.product_service.mappers;

import com.uni.product_service.dtos.out.CartDto;
import com.uni.product_service.dtos.out.CartItemDto;
import com.uni.product_service.models.Cart;
import com.uni.product_service.models.CartItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.math.BigDecimal;

@Mapper(componentModel = "spring", uses = {ProductMapper.class})
public interface CartMapper {

    @Mapping(target = "totalAmount", expression = "java(calculateTotalAmount(cart))")
    CartDto toDto(Cart cart);

    @Mapping(target = "subtotal", expression = "java(calculateSubtotal(cartItem))")
    CartItemDto toCartItemDto(CartItem cartItem);

    default BigDecimal calculateTotalAmount(Cart cart) {
        return cart.getItems().stream()
                .map(this::calculateSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    default BigDecimal calculateSubtotal(CartItem item) {
        return item.getProduct().getPrice()
                .multiply(BigDecimal.valueOf(item.getQuantity()));
    }
}
