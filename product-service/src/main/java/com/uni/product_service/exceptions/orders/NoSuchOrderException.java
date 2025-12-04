package com.uni.product_service.exceptions.orders;

public class NoSuchOrderException extends RuntimeException {
    public NoSuchOrderException(String message) {
        super("Order not found: " + message);
    }
}
