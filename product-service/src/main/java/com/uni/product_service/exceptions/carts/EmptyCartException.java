package com.uni.product_service.exceptions.carts;

public class EmptyCartException extends RuntimeException {
    public EmptyCartException() {
        super("Cannot create order from an empty cart");
    }
}
