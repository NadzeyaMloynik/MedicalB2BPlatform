package com.uni.product_service.models;

public enum OrderStatus {
    PENDING,          // Ожидает обработки
    CONFIRMED,        // Подтвержден
    PROCESSING,       // В обработке
    SHIPPED,          // Отправлен
    DELIVERED,        // Доставлен
    CANCELLED,        // Отменен
    REFUNDED          // Возвращен
}
