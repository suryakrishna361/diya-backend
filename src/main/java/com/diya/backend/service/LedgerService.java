package com.diya.backend.service;

import com.diya.backend.entity.*;
import com.diya.backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LedgerService {

    private final LedgerEntryRepository ledgerEntryRepository;
    private final WholesalerRepository wholesalerRepository;
    private final RetailerRepository retailerRepository;

    // ✅ Fetch wholesaler ledger
    public List<LedgerEntry> getWholesalerLedger(String email, LocalDate from, LocalDate to, String type) {
        Wholesaler wholesaler = wholesalerRepository.findByUserEmail(email)
                .orElseThrow(() -> new RuntimeException("Wholesaler not found"));

        List<LedgerEntry> entries = ledgerEntryRepository.findAll().stream()
                .filter(e -> e.getWholesaler().getId().equals(wholesaler.getId()))
                .filter(e -> (from == null || !e.getEntryDate().toLocalDate().isBefore(from)))
                .filter(e -> (to == null || !e.getEntryDate().toLocalDate().isAfter(to)))
                .collect(Collectors.toList());

        if (type != null) {
            entries = entries.stream()
                    .filter(e -> e.getEntryType().name().equalsIgnoreCase(type))
                    .toList();
        }
        return entries;
    }

    // ✅ Fetch retailer ledger
    public List<LedgerEntry> getRetailerLedger(String email, LocalDate from, LocalDate to, String type) {
        Retailer retailer = retailerRepository.findByUserEmail(email)
                .orElseThrow(() -> new RuntimeException("Retailer not found"));

        List<LedgerEntry> entries = ledgerEntryRepository.findAll().stream()
                .filter(e -> e.getRetailer().getId().equals(retailer.getId()))
                .filter(e -> (from == null || !e.getEntryDate().toLocalDate().isBefore(from)))
                .filter(e -> (to == null || !e.getEntryDate().toLocalDate().isAfter(to)))
                .collect(Collectors.toList());

        if (type != null) {
            entries = entries.stream()
                    .filter(e -> e.getEntryType().name().equalsIgnoreCase(type))
                    .toList();
        }
        return entries;
    }
}
