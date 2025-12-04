package com.uni.product_service.exceptions.categories;

public class CategoryNameAlreadyInUseException extends RuntimeException {
    public CategoryNameAlreadyInUseException(String message) {
        super(message);
    }
}
