package com.uni.product_service.services;

import com.uni.product_service.dtos.create.AddToCartDto;
import com.uni.product_service.dtos.out.CartDto;
import com.uni.product_service.exceptions.carts.NoSuchCartException;
import com.uni.product_service.exceptions.products.NoSuchProductException;
import com.uni.product_service.mappers.CartMapper;
import com.uni.product_service.models.Cart;
import com.uni.product_service.models.CartItem;
import com.uni.product_service.models.Product;
import com.uni.product_service.repositories.CartItemRepository;
import com.uni.product_service.repositories.CartRepository;
import com.uni.product_service.repositories.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final CartMapper cartMapper;

    @Transactional
    public CartDto getOrCreateCart(String userEmail) {
        Cart cart = cartRepository.findByUserEmail(userEmail)
                .orElseGet(() -> {
                    Cart newCart = Cart.builder()
                            .userEmail(userEmail)
                            .build();
                    return cartRepository.save(newCart);
                });
        return cartMapper.toDto(cart);
    }

    @Transactional
    public CartDto addToCart(String userEmail, AddToCartDto addToCartDto) {
        Cart cart = cartRepository.findByUserEmail(userEmail)
                .orElseGet(() -> {
                    Cart newCart = Cart.builder()
                            .userEmail(userEmail)
                            .build();
                    return cartRepository.save(newCart);
                });

        Product product = productRepository.findById(addToCartDto.productId())
                .orElseThrow(() -> new NoSuchProductException(addToCartDto.productId().toString()));

        // Проверяем, есть ли уже товар в корзине
        CartItem existingItem = cartItemRepository.findByCartIdAndProductId(cart.getId(), product.getId())
                .orElse(null);

        if (existingItem != null) {
            // Если товар уже есть, увеличиваем количество
            existingItem.setQuantity(existingItem.getQuantity() + addToCartDto.quantity());
            cartItemRepository.save(existingItem);
        } else {
            // Если товара нет, создаем новый CartItem
            CartItem newItem = CartItem.builder()
                    .cart(cart)
                    .product(product)
                    .quantity(addToCartDto.quantity())
                    .build();
            cart.addItem(newItem);
            cartItemRepository.save(newItem);
        }

        return cartMapper.toDto(cartRepository.save(cart));
    }

    @Transactional
    public CartDto updateCartItemQuantity(String userEmail, Long productId, Integer quantity) {
        Cart cart = cartRepository.findByUserEmail(userEmail)
                .orElseThrow(() -> new NoSuchCartException("userEmail=" + userEmail));

        CartItem cartItem = cartItemRepository.findByCartIdAndProductId(cart.getId(), productId)
                .orElseThrow(() -> new NoSuchProductException("Product not found in cart"));

        if (quantity <= 0) {
            cart.removeItem(cartItem);
            cartItemRepository.delete(cartItem);
        } else {
            cartItem.setQuantity(quantity);
            cartItemRepository.save(cartItem);
        }

        return cartMapper.toDto(cartRepository.save(cart));
    }

    @Transactional
    public void removeFromCart(String userEmail, Long productId) {
        Cart cart = cartRepository.findByUserEmail(userEmail)
                .orElseThrow(() -> new NoSuchCartException("userEmail=" + userEmail));

        CartItem cartItem = cartItemRepository.findByCartIdAndProductId(cart.getId(), productId)
                .orElseThrow(() -> new NoSuchProductException("Product not found in cart"));

        cart.removeItem(cartItem);
        cartItemRepository.delete(cartItem);
        cartRepository.save(cart);
    }

    @Transactional
    public void clearCart(String userEmail) {
        Cart cart = cartRepository.findByUserEmail(userEmail)
                .orElseThrow(() -> new NoSuchCartException("userEmail=" + userEmail));

        cart.getItems().clear();
        cartRepository.save(cart);
    }

    public Cart getCartByUserEmail(String userEmail) {
        return cartRepository.findByUserEmail(userEmail)
                .orElseThrow(() -> new NoSuchCartException("userEmail=" + userEmail));
    }
}
