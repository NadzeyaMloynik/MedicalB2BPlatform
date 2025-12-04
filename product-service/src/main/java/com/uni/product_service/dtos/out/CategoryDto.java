package com.uni.product_service.dtos.out;

public record CategoryDto(
        Long id,
        String name,
        boolean isActive
) {
}
