package com.uni.product_service.dtos.create;

import jakarta.validation.constraints.NotNull;

public record CreateOrderDto(
        @NotNull(message = "User ID is required")
        Long userId
) {
}
