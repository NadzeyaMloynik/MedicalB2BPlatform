package com.uni.product_service.dtos.update;

import jakarta.validation.constraints.NotBlank;

public record UpdateCategoryDto(
        @NotBlank
        String name,
        boolean isActive
) {
}
