package com.uni.product_service.dtos.out;

import java.time.LocalDateTime;

public record ReceiptDto(
        Long id,
        String receiptNumber,
        LocalDateTime issuedAt,
        String details
) {
}
