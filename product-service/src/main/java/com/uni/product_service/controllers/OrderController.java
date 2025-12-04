package com.uni.product_service.controllers;

import com.uni.product_service.dtos.out.OrderDto;
import com.uni.product_service.dtos.out.ReceiptDto;
import com.uni.product_service.dtos.update.UpdateOrderStatusDto;
import com.uni.product_service.models.OrderStatus;
import com.uni.product_service.services.OrderService;
import com.uni.product_service.services.ReceiptService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;
    private final ReceiptService receiptService;

    @PostMapping("/create")
    public ResponseEntity<OrderDto> createOrder(Authentication authentication) {
        String email = authentication.getName();
        return ResponseEntity.ok(orderService.createOrderFromCart(email));
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<OrderDto> getOrder(@PathVariable Long orderId) {
        return ResponseEntity.ok(orderService.getOrder(orderId));
    }

    @GetMapping("/user")
    public ResponseEntity<Page<OrderDto>> getUserOrders(Authentication authentication,
                                                        @RequestParam(required = false) OrderStatus status,
                                                        @RequestParam(defaultValue = "0") int page,
                                                        @RequestParam(defaultValue = "10") int size) {
        String email = authentication.getName();
        return ResponseEntity.ok(orderService.getUserOrders(email, status, page, size));
    }

    @GetMapping
    public ResponseEntity<Page<OrderDto>> getAllOrders(@RequestParam(required = false) OrderStatus status,
                                                       @RequestParam(defaultValue = "0") int page,
                                                       @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(orderService.getAllOrders(status, page, size));
    }

    @PatchMapping("/{orderId}/status")
    public ResponseEntity<OrderDto> updateOrderStatus(@PathVariable Long orderId,
                                                      @RequestBody @Valid UpdateOrderStatusDto updateDto) {
        return ResponseEntity.ok(orderService.updateOrderStatus(orderId, updateDto));
    }

    @GetMapping("/{orderId}/receipt")
    public ResponseEntity<ReceiptDto> getOrderReceipt(@PathVariable Long orderId) {
        return ResponseEntity.ok(receiptService.getReceiptByOrderId(orderId));
    }

    @GetMapping("/receipt/{receiptNumber}")
    public ResponseEntity<ReceiptDto> getReceiptByNumber(@PathVariable String receiptNumber) {
        return ResponseEntity.ok(receiptService.getReceiptByNumber(receiptNumber));
    }
}
