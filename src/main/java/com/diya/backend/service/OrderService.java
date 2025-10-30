package com.diya.backend.service;

import com.diya.backend.entity.OrderItem;
import com.diya.backend.entity.Product;
import com.diya.backend.entity.Retailer;
import com.diya.backend.repository.ProductRepository;
import com.diya.backend.repository.RetailerRepository;
import com.diya.backend.repository.OrderRepository;
import com.diya.backend.repository.OrderItemRepository;
import java.util.stream.Collectors;
import com.diya.backend.entity.Order;
import com.diya.backend.entity.Wholesaler;
import com.diya.backend.repository.WholesalerRepository;
import lombok.RequiredArgsConstructor;

import java.util.UUID;
import java.util.List;
import java.util.Map;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final WholesalerRepository wholesalerRepository;
    private final RetailerRepository retailerRepository;
    private final ProductRepository productRepository;
    private final OrderItemRepository orderItemRepository;

    // ✅ Fetch paginated orders for a wholesaler (with optional status filter)
    public Page<Order> getOrdersForWholesaler(
            String email,
            int page,
            int size,
            String status) {
        Wholesaler wholesaler = wholesalerRepository.findByUserEmail(email)
                .orElseThrow(() -> new RuntimeException("Wholesaler not found for email: " + email));

        Pageable pageable = PageRequest.of(page, size);

        if (status == null || status.isBlank()) {
            return orderRepository.findByWholesaler(wholesaler, pageable);
        } else {
            Order.Status orderStatus = Order.Status.valueOf(status.toUpperCase());
            return orderRepository.findByWholesalerAndStatus(wholesaler, orderStatus, pageable);
        }
    }

    // ✅ Update order status (approval / rejection / progression)
    public Order updateOrderStatus(String email, UUID orderId, String newStatus) {
        Wholesaler wholesaler = wholesalerRepository.findByUserEmail(email)
                .orElseThrow(() -> new RuntimeException("Wholesaler not found for email: " + email));

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        // Ensure the wholesaler owns this order
        if (!order.getWholesaler().getId().equals(wholesaler.getId())) {
            throw new RuntimeException("Access denied: Order not linked to this wholesaler");
        }

        // Update the order status
        Order.Status status = Order.Status.valueOf(newStatus.toUpperCase());
        order.setStatus(status);

        // Mark that the wholesaler acknowledged the order
        order.setAcknowledgedByWholesaler(true);

        return orderRepository.save(order);
    }

    @Transactional
    public Order createOrder(String retailerEmail, UUID wholesalerId, List<Map<String, Object>> items) {
        // 1️⃣ Fetch retailer entity
        Retailer retailer = retailerRepository.findByUserEmail(retailerEmail)
                .orElseThrow(() -> new RuntimeException("Retailer not found for email: " + retailerEmail));

        // 2️⃣ Fetch wholesaler entity
        Wholesaler wholesaler = wholesalerRepository.findByUserId(wholesalerId)

                .orElseThrow(() -> new RuntimeException("Wholesaler not found"));

        // 3️⃣ Create base order
        Order order = Order.builder()
                .retailer(retailer)
                .wholesaler(wholesaler)
                .orderNumber("ORD-" + System.currentTimeMillis())
                .status(Order.Status.PENDING)
                .paymentStatus(Order.PaymentStatus.UNPAID)
                .build();

        order = orderRepository.save(order);

        // 4️⃣ Build order items
        double subtotal = 0.0;

        for (Map<String, Object> itemMap : items) {
            UUID productId = UUID.fromString((String) itemMap.get("productId"));
            int qty = (int) itemMap.get("qty");

            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new RuntimeException("Product not found"));

            double lineTotal = product.getPrice() * qty;
            subtotal += lineTotal;

            OrderItem orderItem = OrderItem.builder()
                    .order(order)
                    .product(product)
                    .productName(product.getName())
                    .qty(qty)
                    .unit(product.getUnit())
                    .unitPrice(product.getPrice())
                    .lineTotal(lineTotal)
                    .build();

            orderItemRepository.save(orderItem);
        }

        // 5️⃣ Update totals in order
        order.setSubtotal(subtotal);
        order.setTaxAmount(subtotal * 0.05); // 5% GST placeholder
        order.setDeliveryCharge(50.0);
        order.setTotalAmount(subtotal + order.getTaxAmount() + order.getDeliveryCharge());

        return orderRepository.save(order);
    }

}
