package com.uni.product_service.services;

import com.uni.product_service.dtos.out.OrderDto;
import com.uni.product_service.dtos.update.UpdateOrderStatusDto;
import com.uni.product_service.exceptions.carts.EmptyCartException;
import com.uni.product_service.exceptions.orders.InvalidOrderStatusTransitionException;
import com.uni.product_service.exceptions.orders.NoSuchOrderException;
import com.uni.product_service.mappers.OrderMapper;
import com.uni.product_service.models.*;
import com.uni.product_service.repositories.OrderRepository;
import com.uni.product_service.repositories.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class OrderService {

    private static final Set<OrderStatus> TERMINAL_STATUSES = Set.of(
            OrderStatus.DELIVERED,
            OrderStatus.CANCELLED,
            OrderStatus.REFUNDED
    );
    private final OrderRepository orderRepository;
    private final CartService cartService;
    private final ReceiptService receiptService;
    private final OrderMapper orderMapper;
    private final ProductRepository productRepository;
    private final com.uni.product_service.repositories.CartItemRepository cartItemRepository;

    @Transactional
    public OrderDto createOrderFromCart(String userEmail) {
        Cart cart = cartService.getCartByUserEmail(userEmail);

        if (cart.getItems().isEmpty()) {
            throw new EmptyCartException();
        }

        Order order = Order.builder()
                .userEmail(userEmail)
                .status(OrderStatus.PENDING)
                .build();

        BigDecimal totalAmount = BigDecimal.ZERO;
        
        for (CartItem cartItem : cart.getItems()) {
            Product product = cartItem.getProduct();

            // Check if sufficient stock is available
            if (product.getStock() < cartItem.getQuantity()) {
                throw new IllegalStateException(
                        String.format("Insufficient stock for product '%s'. Available: %d, Requested: %d",
                                product.getName(), product.getStock(), cartItem.getQuantity())
                );
            }

            // Deduct stock from product
            product.setStock(product.getStock() - cartItem.getQuantity());
            productRepository.save(product);

            BigDecimal priceAtPurchase = product.getPrice();
            BigDecimal itemTotal = priceAtPurchase.multiply(BigDecimal.valueOf(cartItem.getQuantity()));
            totalAmount = totalAmount.add(itemTotal);
            
            OrderItem orderItem = OrderItem.builder()
                    .quantity(cartItem.getQuantity())
                    .product(product)
                    .priceAtPurchase(priceAtPurchase)
                    .subtotal(itemTotal)
                    .build();

            order.addItem(orderItem);
            cartItemRepository.delete(cartItem);
        }

        order.setTotalAmount(totalAmount);
        Order savedOrder = orderRepository.save(order);

        receiptService.createReceipt(savedOrder);

        cartService.clearCart(userEmail);

        return orderMapper.toDto(savedOrder);
    }

    @Transactional(readOnly = true)
    public OrderDto getOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new NoSuchOrderException(orderId.toString()));
        return orderMapper.toDto(order);
    }

    @Transactional(readOnly = true)
    public Page<OrderDto> getUserOrders(String userEmail, OrderStatus status, int page, int size) {
        Sort sort = Sort.by(Sort.Direction.DESC, "createdAt");
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.max(size, 1), sort);

        Page<Order> orders;
        if (status != null) {
            orders = orderRepository.findByUserEmailAndStatus(userEmail, status, pageable);
        } else {
            orders = orderRepository.findByUserEmail(userEmail, pageable);
        }

        return orders.map(orderMapper::toDto);
    }

    @Transactional(readOnly = true)
    public Page<OrderDto> getAllOrders(OrderStatus status, int page, int size) {
        Sort sort = Sort.by(Sort.Direction.DESC, "createdAt");
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.max(size, 1), sort);

        Page<Order> orders;
        if (status != null) {
            orders = orderRepository.findByStatus(status, pageable);
        } else {
            orders = orderRepository.findAll(pageable);
        }

        return orders.map(orderMapper::toDto);
    }

    @Transactional
    public OrderDto updateOrderStatus(Long orderId, UpdateOrderStatusDto updateDto) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new NoSuchOrderException(orderId.toString()));

        OrderStatus currentStatus = order.getStatus();
        OrderStatus newStatus = updateDto.status();

        if (TERMINAL_STATUSES.contains(currentStatus)) {
            throw new InvalidOrderStatusTransitionException(currentStatus, newStatus);
        }

        validateStatusTransition(currentStatus, newStatus);

        order.setStatus(newStatus);
        Order savedOrder = orderRepository.save(order);

        return orderMapper.toDto(savedOrder);
    }

    private void validateStatusTransition(OrderStatus from, OrderStatus to) {
        List<OrderStatus> allowedTransitions = switch (from) {
            case PENDING -> List.of(OrderStatus.CONFIRMED, OrderStatus.CANCELLED);
            case CONFIRMED -> List.of(OrderStatus.PROCESSING, OrderStatus.CANCELLED);
            case PROCESSING -> List.of(OrderStatus.SHIPPED, OrderStatus.CANCELLED);
            case SHIPPED -> List.of(OrderStatus.DELIVERED, OrderStatus.CANCELLED);
            case DELIVERED -> List.of(OrderStatus.REFUNDED);
            case CANCELLED, REFUNDED -> List.of();
        };

        if (!allowedTransitions.contains(to)) {
            throw new InvalidOrderStatusTransitionException(from, to);
        }
    }
}
