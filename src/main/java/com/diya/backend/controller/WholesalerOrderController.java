package com.diya.backend.controller;

import com.diya.backend.entity.Order;
import com.diya.backend.service.OrderService;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/wholesaler/orders")
@RequiredArgsConstructor
public class WholesalerOrderController {

    private final OrderService orderService;

    // ✅ Fetch wholesaler’s incoming orders (optional status filter)
    @GetMapping
    public ResponseEntity<Page<Order>> getOrdersForWholesaler(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();

        Page<Order> orders = orderService.getOrdersForWholesaler(email, page, size, status);
        return ResponseEntity.ok(orders);
    }

    // ✅ Update order status (e.g., CONFIRMED, REJECTED, DISPATCHED)
    @PatchMapping("/{orderId}/status")
    public ResponseEntity<Order> updateOrderStatus(
            @PathVariable UUID orderId,
            @RequestParam String status) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();

        Order updatedOrder = orderService.updateOrderStatus(email, orderId, status);
        return ResponseEntity.ok(updatedOrder);
    }

}
