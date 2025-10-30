package com.diya.backend.repository;

import com.diya.backend.entity.Product;
import com.diya.backend.entity.Wholesaler;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ProductRepository extends JpaRepository<Product, UUID> {

    // Existing non-paginated method (optional to keep)
    List<Product> findByWholesaler(Wholesaler wholesaler);

    // ✅ New paginated + searchable method
    Page<Product> findByWholesalerAndNameContainingIgnoreCase(
            Wholesaler wholesaler,
            String name,
            Pageable pageable);
}
