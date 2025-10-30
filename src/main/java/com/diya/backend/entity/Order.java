package com.diya.backend.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.*;
import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;

@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "id")
@JsonIgnoreProperties({ "hibernateLazyInitializer", "handler" })
@Entity
@Table(name = "orders")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "wholesaler_id", nullable = false)
    private Wholesaler wholesaler;

    @ManyToOne
    @JoinColumn(name = "retailer_id", nullable = false)
    private Retailer retailer;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
    private List<Payment> payments;

    @Column(nullable = false)
    private String orderNumber;

    @Builder.Default
    private LocalDateTime placedAt = LocalDateTime.now();

    @Builder.Default
    @Enumerated(EnumType.STRING)
    private Status status = Status.PENDING;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    private PaymentStatus paymentStatus = PaymentStatus.UNPAID;

    private Double subtotal;
    private Double taxAmount;
    private Double deliveryCharge;
    private Double totalAmount;

    @Builder.Default
    private boolean isSeenByWholesaler = false;

    @Builder.Default
    private boolean isPaidByRetailer = false;

    @Builder.Default
    private boolean isAcknowledgedByWholesaler = false;

    public enum Status {
        PENDING, CONFIRMED, PACKED, DISPATCHED, DELIVERED, CANCELLED, REJECTED
    }

    public enum PaymentStatus {
        UNPAID, PARTIAL, PAID
    }
}
