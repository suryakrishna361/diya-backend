package com.diya.backend.controller;

import com.diya.backend.entity.Order;
import com.diya.backend.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/retailer/orders")
@RequiredArgsConstructor
public class RetailerOrderController {

    private final OrderService orderService;

    // ✅ Retailer places a new order
    @PostMapping
    public ResponseEntity<Order> placeOrder(@RequestBody Map<String, Object> request) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String retailerEmail = auth.getName();

        UUID wholesalerId = UUID.fromString((String) request.get("wholesalerId"));
        // Example: "items" is a List<Map<String, Object>> [{ "productId": "...", "qty":
        // 5 }]
        var items = (java.util.List<Map<String, Object>>) request.get("items");

        Order newOrder = orderService.createOrder(retailerEmail, wholesalerId, items);
        return ResponseEntity.ok(newOrder);
    }
}
