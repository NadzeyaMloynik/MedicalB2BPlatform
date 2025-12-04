package com.uni.product_service.dtos.out;

import com.uni.product_service.models.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderDto(
        Long id,
        String userEmail,
        List<OrderItemDto> items,
        BigDecimal totalAmount,
        OrderStatus status,
        ReceiptDto receipt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
