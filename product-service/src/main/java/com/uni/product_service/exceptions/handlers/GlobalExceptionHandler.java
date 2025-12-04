package com.uni.product_service.exceptions.handlers;

import com.uni.product_service.exceptions.carts.EmptyCartException;
import com.uni.product_service.exceptions.carts.NoSuchCartException;
import com.uni.product_service.exceptions.categories.CategoryNameAlreadyInUseException;
import com.uni.product_service.exceptions.categories.NoSuchCategoryException;
import com.uni.product_service.exceptions.orders.InvalidOrderStatusTransitionException;
import com.uni.product_service.exceptions.orders.NoSuchOrderException;
import com.uni.product_service.exceptions.products.NoSuchProductException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Locale;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    public static final String MESSAGE = "message";
    private final MessageSource messageSource;

    public GlobalExceptionHandler(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    private String getMessage(String key, Object... args) {
        return messageSource.getMessage(key, args, Locale.ENGLISH);
    }

    @ExceptionHandler(NoSuchCategoryException.class)
    public ResponseEntity<Map<String, String>> handleFailedCreateDirectorException(NoSuchCategoryException ex) {
        return ResponseEntity.badRequest().body(Map.of(
                MESSAGE, getMessage("error.category.no-such-category", ex.getMessage())
        ));
    }

    @ExceptionHandler(NoSuchProductException.class)
    public ResponseEntity<Map<String, String>> handleFailedCreateDirectorException(NoSuchProductException ex) {
        return ResponseEntity.badRequest().body(Map.of(
                MESSAGE, getMessage("error.product.no-such-product", ex.getMessage())
        ));
    }

    @ExceptionHandler(CategoryNameAlreadyInUseException.class)
    public ResponseEntity<Map<String, String>> handleCategoryNameAlreadyInUseException(CategoryNameAlreadyInUseException ex) {
        return ResponseEntity.badRequest().body(Map.of(
                MESSAGE, getMessage("error.category.name-already-in-use", ex.getMessage())
        ));
    }

    @ExceptionHandler(NoSuchCartException.class)
    public ResponseEntity<Map<String, String>> handleNoSuchCartException(NoSuchCartException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                MESSAGE, ex.getMessage()
        ));
    }

    @ExceptionHandler(EmptyCartException.class)
    public ResponseEntity<Map<String, String>> handleEmptyCartException(EmptyCartException ex) {
        return ResponseEntity.badRequest().body(Map.of(
                MESSAGE, ex.getMessage()
        ));
    }

    @ExceptionHandler(NoSuchOrderException.class)
    public ResponseEntity<Map<String, String>> handleNoSuchOrderException(NoSuchOrderException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                MESSAGE, ex.getMessage()
        ));
    }

    @ExceptionHandler(InvalidOrderStatusTransitionException.class)
    public ResponseEntity<Map<String, String>> handleInvalidOrderStatusTransitionException(InvalidOrderStatusTransitionException ex) {
        return ResponseEntity.badRequest().body(Map.of(
                MESSAGE, ex.getMessage()
        ));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleGeneralError(Exception ex) {
        log.error(ex.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                MESSAGE, getMessage("error.internal")
        ));
    }

}
