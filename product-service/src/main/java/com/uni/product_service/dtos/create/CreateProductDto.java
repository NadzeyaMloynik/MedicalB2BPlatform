package com.uni.product_service.dtos.create;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

public record CreateProductDto(
        @NotNull
        Long companyId,
        @NotBlank
        String name,
        String description,
        @NotNull
        BigDecimal netPrice,
        String sku,
        @NotNull
        int stock,
        @NotNull
        Long categoryId,
        List<String> imageUrls
) {
}
