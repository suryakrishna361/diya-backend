package com.diya.backend.controller;

import com.diya.backend.entity.Payment;
import com.diya.backend.service.PaymentService;
import com.diya.backend.repository.PaymentRepository;
import com.diya.backend.entity.Wholesaler;
import com.diya.backend.repository.WholesalerRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/wholesaler/payments")
@RequiredArgsConstructor
public class WholesalerPaymentController {

    private final PaymentService paymentService;
    private final PaymentRepository paymentRepository;
    private final WholesalerRepository wholesalerRepository;

    // ✅ Verify payment
    @PatchMapping("/{paymentId}/verify")
    public ResponseEntity<Payment> verifyPayment(@PathVariable UUID paymentId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String wholesalerEmail = auth.getName();

        Payment verified = paymentService.verifyPayment(wholesalerEmail, paymentId);
        return ResponseEntity.ok(verified);
    }

    // ✅ View all payments linked to wholesaler
    @GetMapping
    public ResponseEntity<List<Payment>> getAllPayments() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();

        Wholesaler wholesaler = wholesalerRepository.findByUserEmail(email)
                .orElseThrow(() -> new RuntimeException("Wholesaler not found"));

        List<Payment> payments = paymentRepository.findByWholesalerAndRetailer(wholesaler, null);
        return ResponseEntity.ok(payments);
    }
}
