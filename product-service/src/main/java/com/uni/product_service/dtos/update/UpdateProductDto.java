package com.uni.product_service.dtos.update;

import com.uni.product_service.dtos.out.ImageDto;

import java.math.BigDecimal;
import java.util.List;

public record UpdateProductDto(
        String name,
        String description,
        BigDecimal netPrice,
        String sku,
        int stock,
        Long categoryId,
        List<ImageDto> images
) {
}
