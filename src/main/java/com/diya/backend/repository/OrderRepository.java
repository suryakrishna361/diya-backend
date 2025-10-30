package com.diya.backend.repository;

import com.diya.backend.entity.Order;
import com.diya.backend.entity.Wholesaler;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface OrderRepository extends JpaRepository<Order, UUID> {

    // ✅ Fetch all orders for a wholesaler (paginated)
    Page<Order> findByWholesaler(Wholesaler wholesaler, Pageable pageable);

    // ✅ Filter by status (optional)
    Page<Order> findByWholesalerAndStatus(
            Wholesaler wholesaler,
            Order.Status status,
            Pageable pageable);
}
