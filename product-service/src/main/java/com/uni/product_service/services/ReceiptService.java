package com.uni.product_service.services;

import com.uni.product_service.dtos.out.ReceiptDto;
import com.uni.product_service.exceptions.orders.NoSuchOrderException;
import com.uni.product_service.mappers.ReceiptMapper;
import com.uni.product_service.models.Order;
import com.uni.product_service.models.OrderItem;
import com.uni.product_service.models.Receipt;
import com.uni.product_service.repositories.ReceiptRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReceiptService {

    private final ReceiptRepository receiptRepository;
    private final ReceiptMapper receiptMapper;

    @Transactional
    public Receipt createReceipt(Order order) {
        String receiptNumber = generateReceiptNumber();
        String details = generateReceiptDetails(order);

        Receipt receipt = Receipt.builder()
                .order(order)
                .receiptNumber(receiptNumber)
                .details(details)
                .build();

        return receiptRepository.save(receipt);
    }

    public ReceiptDto getReceiptByOrderId(Long orderId) {
        Receipt receipt = receiptRepository.findByOrderId(orderId)
                .orElseThrow(() -> new NoSuchOrderException("Receipt not found for order: " + orderId));
        return receiptMapper.toDto(receipt);
    }

    public ReceiptDto getReceiptByNumber(String receiptNumber) {
        Receipt receipt = receiptRepository.findByReceiptNumber(receiptNumber)
                .orElseThrow(() -> new NoSuchOrderException("Receipt not found: " + receiptNumber));
        return receiptMapper.toDto(receipt);
    }

    private String generateReceiptNumber() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String uniqueId = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return "RCP-" + timestamp + "-" + uniqueId;
    }

    private String generateReceiptDetails(Order order) {
        StringBuilder details = new StringBuilder();
        details.append("========================================\n");
        details.append("           RECEIPT / ЧЕК                \n");
        details.append("========================================\n\n");
        details.append("Order ID: ").append(order.getId()).append("\n");
        details.append("Date: ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss"))).append("\n");
        details.append("Customer email: ").append(order.getUserEmail()).append("\n\n");
        details.append("----------------------------------------\n");
        details.append("ITEMS:\n");
        details.append("----------------------------------------\n\n");

        for (OrderItem item : order.getItems()) {
            details.append(String.format("%-30s\n", item.getProduct().getName()));
            details.append(String.format("  Qty: %d x %.2f = %.2f\n",
                    item.getQuantity(),
                    item.getPriceAtPurchase(),
                    item.getSubtotal()));
        }

        details.append("\n----------------------------------------\n");
        details.append(String.format("TOTAL: %.2f\n", order.getTotalAmount()));
        details.append("========================================\n");
        details.append("         Thank you for your order!      \n");
        details.append("         Спасибо за ваш заказ!          \n");
        details.append("========================================\n");

        return details.toString();
    }
}
