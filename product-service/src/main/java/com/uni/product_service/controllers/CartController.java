package com.uni.product_service.controllers;

import com.uni.product_service.dtos.create.AddToCartDto;
import com.uni.product_service.dtos.out.CartDto;
import com.uni.product_service.services.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/cart")
public class CartController {

    private final CartService cartService;

    @GetMapping
    public ResponseEntity<CartDto> getCart(Authentication authentication) {
        String email = authentication.getName();
        return ResponseEntity.ok(cartService.getOrCreateCart(email));
    }

    @PostMapping("/items")
    public ResponseEntity<CartDto> addToCart(Authentication authentication,
                                            @RequestBody @Valid AddToCartDto addToCartDto) {
        String email = authentication.getName();
        return ResponseEntity.ok(cartService.addToCart(email, addToCartDto));
    }

    @PutMapping("/items/{productId}")
    public ResponseEntity<CartDto> updateCartItemQuantity(Authentication authentication,
                                                          @PathVariable Long productId,
                                                          @RequestParam Integer quantity) {
        String email = authentication.getName();
        return ResponseEntity.ok(cartService.updateCartItemQuantity(email, productId, quantity));
    }

    @DeleteMapping("/items/{productId}")
    public ResponseEntity<Void> removeFromCart(Authentication authentication,
                                               @PathVariable Long productId) {
        String email = authentication.getName();
        cartService.removeFromCart(email, productId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping
    public ResponseEntity<Void> clearCart(Authentication authentication) {
        String email = authentication.getName();
        cartService.clearCart(email);
        return ResponseEntity.ok().build();
    }
}
