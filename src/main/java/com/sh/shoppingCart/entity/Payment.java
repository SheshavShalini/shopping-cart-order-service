package com.sh.shoppingCart.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "payment")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long paymentId;

    // Owning side of the Order <-> Payment relationship — @JoinColumn here
    // creates the payment.order_id FK column. This is the field Order's
    // `mappedBy = "order"` refers back to.
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false, unique = true)
    private Order order;

    // The idempotency key discussed in the design doc — DB-level UNIQUE
    // constraint means a duplicate webhook/event fails on INSERT rather than
    // relying on an application-level "check if exists" query beforehand.
    @Column(nullable = false, unique = true)
    private String transactionRef;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus status;

    @Column(nullable = false)
    private BigDecimal amount;

    @Builder.Default
    private LocalDateTime processedAt = LocalDateTime.now();
}
