package com.uni.product_service.dtos.create;

import jakarta.validation.constraints.NotBlank;

public record CreateCategoryDto(
        @NotBlank
        String name,
        boolean isActive
) {
}
