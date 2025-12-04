package com.uni.product_service.services;

import com.uni.product_service.dtos.create.AddToCartDto;
import com.uni.product_service.dtos.out.CartDto;
import com.uni.product_service.exceptions.carts.NoSuchCartException;
import com.uni.product_service.exceptions.products.NoSuchProductException;
import com.uni.product_service.mappers.CartMapper;
import com.uni.product_service.models.Cart;
import com.uni.product_service.models.CartItem;
import com.uni.product_service.models.Category;
import com.uni.product_service.models.Product;
import com.uni.product_service.repositories.CartItemRepository;
import com.uni.product_service.repositories.CartRepository;
import com.uni.product_service.repositories.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("CartService Unit Tests")
class CartServiceTest {

    @Mock
    private CartRepository cartRepository;

    @Mock
    private CartItemRepository cartItemRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CartMapper cartMapper;

    @InjectMocks
    private CartService cartService;

    private Cart cart;
    private Product product;
    private CartItem cartItem;
    private CartDto cartDto;
    private String userEmail = "user@example.com";

    @BeforeEach
    void setUp() {
        Category category = Category.builder()
                .id(1L)
                .name("Electronics")
                .isActive(true)
                .build();

        product = Product.builder()
                .id(1L)
                .companyId(1L)
                .name("Test Product")
                .description("Test Description")
                .netPrice(new BigDecimal("100.00"))
                .price(new BigDecimal("107.00"))
                .sku("SKU-001")
                .stock(10)
                .isActive(true)
                .category(category)
                .build();

        cart = Cart.builder()
                .id(1L)
                .userEmail(userEmail)
                .items(new ArrayList<>())
                .build();

        cartItem = CartItem.builder()
                .id(1L)
                .cart(cart)
                .product(product)
                .quantity(2)
                .build();

        cartDto = new CartDto(1L, new ArrayList<>(), BigDecimal.ZERO, null, null);
    }

    @Test
    @DisplayName("Should get existing cart")
    void testGetOrCreateCart_ExistingCart() {
        // Given
        when(cartRepository.findByUserEmail(userEmail)).thenReturn(Optional.of(cart));
        when(cartMapper.toDto(cart)).thenReturn(cartDto);

        // When
        CartDto result = cartService.getOrCreateCart(userEmail);

        // Then
        assertNotNull(result);
        verify(cartRepository, times(1)).findByUserEmail(userEmail);
        verify(cartRepository, never()).save(any(Cart.class));
    }

    @Test
    @DisplayName("Should create new cart when not exists")
    void testGetOrCreateCart_NewCart() {
        // Given
        when(cartRepository.findByUserEmail(userEmail)).thenReturn(Optional.empty());
        when(cartRepository.save(any(Cart.class))).thenAnswer(invocation -> {
            Cart savedCart = invocation.getArgument(0);
            savedCart.setId(1L);
            return savedCart;
        });
        when(cartMapper.toDto(any(Cart.class))).thenReturn(cartDto);

        // When
        CartDto result = cartService.getOrCreateCart(userEmail);

        // Then
        assertNotNull(result);
        verify(cartRepository, times(1)).findByUserEmail(userEmail);
        verify(cartRepository, times(1)).save(any(Cart.class));
    }

    @Test
    @DisplayName("Should add new product to cart")
    void testAddToCart_NewProduct() {
        // Given
        AddToCartDto addToCartDto = new AddToCartDto(1L, 2);
        when(cartRepository.findByUserEmail(userEmail)).thenReturn(Optional.of(cart));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(cartItemRepository.findByCartIdAndProductId(1L, 1L)).thenReturn(Optional.empty());
        when(cartRepository.save(any(Cart.class))).thenReturn(cart);
        when(cartMapper.toDto(cart)).thenReturn(cartDto);

        // When
        CartDto result = cartService.addToCart(userEmail, addToCartDto);

        // Then
        assertNotNull(result);
        verify(productRepository, times(1)).findById(1L);
        verify(cartItemRepository, times(1)).findByCartIdAndProductId(1L, 1L);
        verify(cartItemRepository, times(1)).save(any(CartItem.class));
        verify(cartRepository, times(1)).save(cart);
    }

    @Test
    @DisplayName("Should update quantity when product already in cart")
    void testAddToCart_ExistingProduct() {
        // Given
        AddToCartDto addToCartDto = new AddToCartDto(1L, 3);
        when(cartRepository.findByUserEmail(userEmail)).thenReturn(Optional.of(cart));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(cartItemRepository.findByCartIdAndProductId(1L, 1L)).thenReturn(Optional.of(cartItem));
        when(cartRepository.save(any(Cart.class))).thenReturn(cart);
        when(cartMapper.toDto(cart)).thenReturn(cartDto);

        // When
        CartDto result = cartService.addToCart(userEmail, addToCartDto);

        // Then
        assertNotNull(result);
        assertEquals(5, cartItem.getQuantity()); // 2 + 3
        verify(cartItemRepository, times(1)).save(cartItem);
        verify(cartRepository, times(1)).save(cart);
    }

    @Test
    @DisplayName("Should throw exception when product not found")
    void testAddToCart_ProductNotFound() {
        // Given
        AddToCartDto addToCartDto = new AddToCartDto(1L, 2);
        when(cartRepository.findByUserEmail(userEmail)).thenReturn(Optional.of(cart));
        when(productRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(NoSuchProductException.class, () -> {
            cartService.addToCart(userEmail, addToCartDto);
        });
        verify(productRepository, times(1)).findById(1L);
        verify(cartItemRepository, never()).save(any(CartItem.class));
    }

    @Test
    @DisplayName("Should update cart item quantity")
    void testUpdateCartItemQuantity_Success() {
        // Given
        when(cartRepository.findByUserEmail(userEmail)).thenReturn(Optional.of(cart));
        when(cartItemRepository.findByCartIdAndProductId(1L, 1L)).thenReturn(Optional.of(cartItem));
        when(cartRepository.save(any(Cart.class))).thenReturn(cart);
        when(cartMapper.toDto(cart)).thenReturn(cartDto);

        // When
        CartDto result = cartService.updateCartItemQuantity(userEmail, 1L, 5);

        // Then
        assertNotNull(result);
        assertEquals(5, cartItem.getQuantity());
        verify(cartItemRepository, times(1)).save(cartItem);
        verify(cartRepository, times(1)).save(cart);
    }

    @Test
    @DisplayName("Should remove item when quantity is zero")
    void testUpdateCartItemQuantity_RemoveItem() {
        // Given
        cart.getItems().add(cartItem);
        when(cartRepository.findByUserEmail(userEmail)).thenReturn(Optional.of(cart));
        when(cartItemRepository.findByCartIdAndProductId(1L, 1L)).thenReturn(Optional.of(cartItem));
        when(cartRepository.save(any(Cart.class))).thenReturn(cart);
        when(cartMapper.toDto(cart)).thenReturn(cartDto);

        // When
        CartDto result = cartService.updateCartItemQuantity(userEmail, 1L, 0);

        // Then
        assertNotNull(result);
        verify(cartItemRepository, times(1)).delete(cartItem);
        verify(cartItemRepository, never()).save(any(CartItem.class));
        verify(cartRepository, times(1)).save(cart);
    }

    @Test
    @DisplayName("Should throw exception when cart not found for update")
    void testUpdateCartItemQuantity_CartNotFound() {
        // Given
        when(cartRepository.findByUserEmail(userEmail)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(NoSuchCartException.class, () -> {
            cartService.updateCartItemQuantity(userEmail, 1L, 5);
        });
        verify(cartRepository, times(1)).findByUserEmail(userEmail);
    }

    @Test
    @DisplayName("Should remove product from cart")
    void testRemoveFromCart_Success() {
        // Given
        cart.getItems().add(cartItem);
        when(cartRepository.findByUserEmail(userEmail)).thenReturn(Optional.of(cart));
        when(cartItemRepository.findByCartIdAndProductId(1L, 1L)).thenReturn(Optional.of(cartItem));
        when(cartRepository.save(any(Cart.class))).thenReturn(cart);

        // When
        cartService.removeFromCart(userEmail, 1L);

        // Then
        verify(cartItemRepository, times(1)).delete(cartItem);
        verify(cartRepository, times(1)).save(cart);
    }

    @Test
    @DisplayName("Should throw exception when cart not found for remove")
    void testRemoveFromCart_CartNotFound() {
        // Given
        when(cartRepository.findByUserEmail(userEmail)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(NoSuchCartException.class, () -> {
            cartService.removeFromCart(userEmail, 1L);
        });
        verify(cartRepository, times(1)).findByUserEmail(userEmail);
    }

    @Test
    @DisplayName("Should clear cart")
    void testClearCart_Success() {
        // Given
        cart.getItems().add(cartItem);
        when(cartRepository.findByUserEmail(userEmail)).thenReturn(Optional.of(cart));
        when(cartRepository.save(any(Cart.class))).thenReturn(cart);

        // When
        cartService.clearCart(userEmail);

        // Then
        assertTrue(cart.getItems().isEmpty());
        verify(cartRepository, times(1)).findByUserEmail(userEmail);
        verify(cartRepository, times(1)).save(cart);
    }

    @Test
    @DisplayName("Should throw exception when cart not found for clear")
    void testClearCart_CartNotFound() {
        // Given
        when(cartRepository.findByUserEmail(userEmail)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(NoSuchCartException.class, () -> {
            cartService.clearCart(userEmail);
        });
        verify(cartRepository, times(1)).findByUserEmail(userEmail);
    }

    @Test
    @DisplayName("Should get cart by user email")
    void testGetCartByUserEmail_Success() {
        // Given
        when(cartRepository.findByUserEmail(userEmail)).thenReturn(Optional.of(cart));

        // When
        Cart result = cartService.getCartByUserEmail(userEmail);

        // Then
        assertNotNull(result);
        assertEquals(userEmail, result.getUserEmail());
        verify(cartRepository, times(1)).findByUserEmail(userEmail);
    }

    @Test
    @DisplayName("Should throw exception when cart not found")
    void testGetCartByUserEmail_NotFound() {
        // Given
        when(cartRepository.findByUserEmail(userEmail)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(NoSuchCartException.class, () -> {
            cartService.getCartByUserEmail(userEmail);
        });
        verify(cartRepository, times(1)).findByUserEmail(userEmail);
    }
}

