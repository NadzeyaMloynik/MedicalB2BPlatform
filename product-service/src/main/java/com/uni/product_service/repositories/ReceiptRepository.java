package com.uni.product_service.repositories;

import com.uni.product_service.models.Receipt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ReceiptRepository extends JpaRepository<Receipt, Long> {
    Optional<Receipt> findByOrderId(Long orderId);
    Optional<Receipt> findByReceiptNumber(String receiptNumber);
}
