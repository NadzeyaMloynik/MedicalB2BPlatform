package com.uni.product_service.dtos.out;

import java.math.BigDecimal;

public record OrderItemDto(
        Long id,
        ProductDto product,
        Integer quantity,
        BigDecimal priceAtPurchase,
        BigDecimal subtotal
) {
}
