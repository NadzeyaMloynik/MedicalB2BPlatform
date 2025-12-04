package com.uni.product_service.exceptions.carts;

public class NoSuchCartException extends RuntimeException {
    public NoSuchCartException(String message) {
        super("Cart not found: " + message);
    }
}
