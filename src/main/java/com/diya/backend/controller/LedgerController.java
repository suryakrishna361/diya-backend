package com.diya.backend.controller;

import com.diya.backend.entity.LedgerEntry;
import com.diya.backend.service.LedgerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/ledger")
@RequiredArgsConstructor
public class LedgerController {

    private final LedgerService ledgerService;

    // ✅ Wholesaler ledger view
    @GetMapping("/wholesaler")
    public ResponseEntity<List<LedgerEntry>> getWholesalerLedger(
            @RequestParam(required = false) String fromDate,
            @RequestParam(required = false) String toDate,
            @RequestParam(required = false) String type // CREDIT or DEBIT
    ) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();

        LocalDate from = fromDate != null ? LocalDate.parse(fromDate) : null;
        LocalDate to = toDate != null ? LocalDate.parse(toDate) : null;

        return ResponseEntity.ok(ledgerService.getWholesalerLedger(email, from, to, type));
    }

    // ✅ Retailer ledger view
    @GetMapping("/retailer")
    public ResponseEntity<List<LedgerEntry>> getRetailerLedger(
            @RequestParam(required = false) String fromDate,
            @RequestParam(required = false) String toDate,
            @RequestParam(required = false) String type) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();

        LocalDate from = fromDate != null ? LocalDate.parse(fromDate) : null;
        LocalDate to = toDate != null ? LocalDate.parse(toDate) : null;

        return ResponseEntity.ok(ledgerService.getRetailerLedger(email, from, to, type));
    }
}
