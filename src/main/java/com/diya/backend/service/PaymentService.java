package com.diya.backend.service;

import com.diya.backend.entity.*;
import com.diya.backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final RetailerRepository retailerRepository;
    private final WholesalerRepository wholesalerRepository;
    private final LedgerEntryRepository ledgerEntryRepository;

    /**
     * ✅ 1️⃣ Retailer records a new payment attempt
     * Creates a Payment record and a CREDIT entry for retailer’s ledger.
     */
    @Transactional
    public Payment recordPayment(String retailerEmail, UUID orderId, Double amount, String method, String reference) {
        Retailer retailer = retailerRepository.findByUserEmail(retailerEmail)
                .orElseThrow(() -> new RuntimeException("Retailer not found"));

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        Wholesaler wholesaler = order.getWholesaler();

        // Create the payment record
        Payment payment = Payment.builder()
                .order(order)
                .wholesaler(wholesaler)
                .retailer(retailer)
                .amount(amount)
                .method(method)
                .reference(reference)
                .isMarkedByRetailer(true)
                .isVerifiedByWholesaler(false)
                .createdAt(LocalDateTime.now())
                .build();

        paymentRepository.save(payment);

        // Ledger entry (CREDIT for retailer — paid out money)
        LedgerEntry retailerLedger = LedgerEntry.builder()
                .wholesaler(wholesaler)
                .retailer(retailer)
                .order(order)
                .entryType(LedgerEntry.EntryType.CREDIT)
                .amount(amount)
                .description("Payment made via " + method + " [Ref: " + reference + "]")
                .entryDate(LocalDateTime.now())
                .build();
        ledgerEntryRepository.save(retailerLedger);

        return payment;
    }

    /**
     * ✅ 2️⃣ Wholesaler verifies a payment.
     * Marks payment as verified, creates a DEBIT entry for wholesaler,
     * and recalculates order’s overall payment status.
     */
    @Transactional
    public Payment verifyPayment(String wholesalerEmail, UUID paymentId) {
        Wholesaler wholesaler = wholesalerRepository.findByUserEmail(wholesalerEmail)
                .orElseThrow(() -> new RuntimeException("Wholesaler not found"));

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        // Ownership check
        if (!payment.getWholesaler().getId().equals(wholesaler.getId())) {
            throw new RuntimeException("Access denied: Payment not linked to this wholesaler");
        }

        // If already verified, skip double-ledger entries
        if (payment.isVerifiedByWholesaler()) {
            return payment;
        }

        // Mark payment as verified
        payment.setVerifiedByWholesaler(true);
        payment.setVerifiedAt(LocalDateTime.now());
        paymentRepository.save(payment);

        // Ledger entry (DEBIT for wholesaler — money received)
        LedgerEntry wholesalerLedger = LedgerEntry.builder()
                .wholesaler(wholesaler)
                .retailer(payment.getRetailer())
                .order(payment.getOrder())
                .entryType(LedgerEntry.EntryType.DEBIT)
                .amount(payment.getAmount())
                .description("Payment verified from retailer via " + payment.getMethod())
                .entryDate(LocalDateTime.now())
                .build();
        ledgerEntryRepository.save(wholesalerLedger);

        // Update order’s payment status (UNPAID → PARTIAL → PAID)
        updateOrderPaymentStatus(payment.getOrder());

        return payment;
    }

    /**
     * ✅ 3️⃣ Auto-update order’s payment status based on verified payments only.
     */
    private void updateOrderPaymentStatus(Order order) {
        List<Payment> allPayments = paymentRepository.findByOrder(order);

        double totalVerifiedPaid = allPayments.stream()
                .filter(Payment::isVerifiedByWholesaler)
                .mapToDouble(Payment::getAmount)
                .sum();

        double totalOrderAmount = order.getTotalAmount();

        if (totalVerifiedPaid <= 0) {
            order.setPaymentStatus(Order.PaymentStatus.UNPAID);
        } else if (totalVerifiedPaid < totalOrderAmount) {
            order.setPaymentStatus(Order.PaymentStatus.PARTIAL);
        } else {
            order.setPaymentStatus(Order.PaymentStatus.PAID);
        }

        orderRepository.save(order);
    }
}
