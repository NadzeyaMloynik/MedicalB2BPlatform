package com.uni.product_service.dtos.out;

import java.math.BigDecimal;
import java.util.List;

public record ProductDto(
        Long id,
        Long companyId,
        String name,
        String description,
        BigDecimal netPrice,
        BigDecimal price,
        String sku,
        int stock,
        boolean isActive,
        CategoryDto category,
        List<ImageDto> images
) {
}
