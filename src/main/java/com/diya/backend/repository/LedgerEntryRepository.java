package com.diya.backend.repository;

import com.diya.backend.entity.LedgerEntry;
import com.diya.backend.entity.Wholesaler;
import com.diya.backend.entity.Retailer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface LedgerEntryRepository extends JpaRepository<LedgerEntry, UUID> {

    List<LedgerEntry> findByWholesalerAndRetailerOrderByEntryDateDesc(Wholesaler wholesaler, Retailer retailer);
}
