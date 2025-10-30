package com.diya.backend.controller;

import com.diya.backend.entity.Payment;
import com.diya.backend.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/retailer/payments")
@RequiredArgsConstructor
public class RetailerPaymentController {

    private final PaymentService paymentService;

    // ✅ Retailer records a payment for an order
    @PostMapping
    public ResponseEntity<Payment> recordPayment(@RequestBody Map<String, Object> body) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String retailerEmail = auth.getName();

        UUID orderId = UUID.fromString((String) body.get("orderId"));
        Double amount = Double.valueOf(body.get("amount").toString());
        String method = (String) body.getOrDefault("method", "manual");
        String reference = (String) body.getOrDefault("reference", "N/A");

        Payment payment = paymentService.recordPayment(retailerEmail, orderId, amount, method, reference);
        return ResponseEntity.ok(payment);
    }
}
