package com.diya.backend.repository;

import com.diya.backend.entity.Wholesaler;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface WholesalerRepository extends JpaRepository<Wholesaler, UUID> {
    Optional<Wholesaler> findByUserEmail(String email);

    Optional<Wholesaler> findByUserId(UUID userId);

}
