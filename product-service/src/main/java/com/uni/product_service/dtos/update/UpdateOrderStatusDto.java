package com.uni.product_service.dtos.update;

import com.uni.product_service.models.OrderStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateOrderStatusDto(
        @NotNull(message = "Status is required")
        OrderStatus status
) {
}
