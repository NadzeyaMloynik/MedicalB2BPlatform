package com.uni.product_service.exceptions.orders;

import com.uni.product_service.models.OrderStatus;

public class InvalidOrderStatusTransitionException extends RuntimeException {
    public InvalidOrderStatusTransitionException(OrderStatus from, OrderStatus to) {
        super(String.format("Invalid order status transition from %s to %s", from, to));
    }
}
