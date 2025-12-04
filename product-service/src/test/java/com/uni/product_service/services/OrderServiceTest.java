package com.uni.product_service.services;

import com.uni.product_service.dtos.out.OrderDto;
import com.uni.product_service.dtos.update.UpdateOrderStatusDto;
import com.uni.product_service.exceptions.carts.EmptyCartException;
import com.uni.product_service.exceptions.orders.InvalidOrderStatusTransitionException;
import com.uni.product_service.exceptions.orders.NoSuchOrderException;
import com.uni.product_service.mappers.OrderMapper;
import com.uni.product_service.models.*;
import com.uni.product_service.repositories.CartItemRepository;
import com.uni.product_service.repositories.OrderRepository;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("OrderService Unit Tests")
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private CartService cartService;

    @Mock
    private ReceiptService receiptService;

    @Mock
    private OrderMapper orderMapper;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CartItemRepository cartItemRepository;

    @InjectMocks
    private OrderService orderService;

    private Cart cart;
    private Product product;
    private CartItem cartItem;
    private Order order;
    private OrderDto orderDto;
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

        cart.getItems().add(cartItem);

        order = Order.builder()
                .id(1L)
                .userEmail(userEmail)
                .status(OrderStatus.PENDING)
                .totalAmount(new BigDecimal("214.00"))
                .items(new ArrayList<>())
                .build();

        orderDto = new OrderDto(1L, userEmail, new ArrayList<>(), new BigDecimal("214.00"),
                OrderStatus.PENDING, null, null, null);
    }

    @Test
    @DisplayName("Should throw exception when cart is empty")
    void testCreateOrderFromCart_EmptyCart() {
        // Given
        Cart emptyCart = Cart.builder()
                .id(1L)
                .userEmail(userEmail)
                .items(new ArrayList<>())
                .build();
        when(cartService.getCartByUserEmail(userEmail)).thenReturn(emptyCart);

        // When & Then
        assertThrows(EmptyCartException.class, () -> {
            orderService.createOrderFromCart(userEmail);
        });
        verify(cartService, times(1)).getCartByUserEmail(userEmail);
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    @DisplayName("Should throw exception when insufficient stock")
    void testCreateOrderFromCart_InsufficientStock() {
        // Given
        product.setStock(1); // Only 1 in stock, but cart has 2
        when(cartService.getCartByUserEmail(userEmail)).thenReturn(cart);

        // When & Then
        assertThrows(IllegalStateException.class, () -> {
            orderService.createOrderFromCart(userEmail);
        });
        verify(cartService, times(1)).getCartByUserEmail(userEmail);
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    @DisplayName("Should get order by id")
    void testGetOrder_Success() {
        // Given
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderMapper.toDto(order)).thenReturn(orderDto);

        // When
        OrderDto result = orderService.getOrder(1L);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.id());
        verify(orderRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Should throw exception when order not found")
    void testGetOrder_NotFound() {
        // Given
        when(orderRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(NoSuchOrderException.class, () -> {
            orderService.getOrder(1L);
        });
        verify(orderRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Should update order status successfully")
    void testUpdateOrderStatus_Success() {
        // Given
        UpdateOrderStatusDto updateDto = new UpdateOrderStatusDto(OrderStatus.CONFIRMED);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenReturn(order);
        when(orderMapper.toDto(any(Order.class))).thenReturn(orderDto);

        // When
        OrderDto result = orderService.updateOrderStatus(1L, updateDto);

        // Then
        assertNotNull(result);
        assertEquals(OrderStatus.CONFIRMED, order.getStatus());
        verify(orderRepository, times(1)).findById(1L);
        verify(orderRepository, times(1)).save(order);
    }

    @Test
    @DisplayName("Should throw exception when order not found for update")
    void testUpdateOrderStatus_OrderNotFound() {
        // Given
        UpdateOrderStatusDto updateDto = new UpdateOrderStatusDto(OrderStatus.CONFIRMED);
        when(orderRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(NoSuchOrderException.class, () -> {
            orderService.updateOrderStatus(1L, updateDto);
        });
        verify(orderRepository, times(1)).findById(1L);
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    @DisplayName("Should throw exception when transitioning from terminal status")
    void testUpdateOrderStatus_TerminalStatus() {
        // Given
        order.setStatus(OrderStatus.DELIVERED);
        UpdateOrderStatusDto updateDto = new UpdateOrderStatusDto(OrderStatus.CONFIRMED);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        // When & Then
        assertThrows(InvalidOrderStatusTransitionException.class, () -> {
            orderService.updateOrderStatus(1L, updateDto);
        });
        verify(orderRepository, times(1)).findById(1L);
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    @DisplayName("Should allow valid status transition from PENDING to CONFIRMED")
    void testUpdateOrderStatus_ValidTransition_PendingToConfirmed() {
        // Given
        UpdateOrderStatusDto updateDto = new UpdateOrderStatusDto(OrderStatus.CONFIRMED);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenReturn(order);
        when(orderMapper.toDto(any(Order.class))).thenReturn(orderDto);

        // When
        OrderDto result = orderService.updateOrderStatus(1L, updateDto);

        // Then
        assertNotNull(result);
        assertEquals(OrderStatus.CONFIRMED, order.getStatus());
    }

    @Test
    @DisplayName("Should allow valid status transition from CONFIRMED to PROCESSING")
    void testUpdateOrderStatus_ValidTransition_ConfirmedToProcessing() {
        // Given
        order.setStatus(OrderStatus.CONFIRMED);
        UpdateOrderStatusDto updateDto = new UpdateOrderStatusDto(OrderStatus.PROCESSING);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenReturn(order);
        when(orderMapper.toDto(any(Order.class))).thenReturn(orderDto);

        // When
        OrderDto result = orderService.updateOrderStatus(1L, updateDto);

        // Then
        assertNotNull(result);
        assertEquals(OrderStatus.PROCESSING, order.getStatus());
    }

    @Test
    @DisplayName("Should throw exception for invalid status transition")
    void testUpdateOrderStatus_InvalidTransition() {
        // Given
        order.setStatus(OrderStatus.PENDING);
        UpdateOrderStatusDto updateDto = new UpdateOrderStatusDto(OrderStatus.PROCESSING);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        // When & Then
        assertThrows(InvalidOrderStatusTransitionException.class, () -> {
            orderService.updateOrderStatus(1L, updateDto);
        });
    }

    @Test
    @DisplayName("Should allow cancellation from any non-terminal status")
    void testUpdateOrderStatus_Cancellation() {
        // Given
        UpdateOrderStatusDto updateDto = new UpdateOrderStatusDto(OrderStatus.CANCELLED);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenReturn(order);
        when(orderMapper.toDto(any(Order.class))).thenReturn(orderDto);

        // When
        OrderDto result = orderService.updateOrderStatus(1L, updateDto);

        // Then
        assertNotNull(result);
        assertEquals(OrderStatus.CANCELLED, order.getStatus());
    }
}

