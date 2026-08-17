package com.sh.shoppingCart.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "product")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long itemId;

    @Column(nullable = false)
    private String itemName;

    @Column(nullable = false)
    private BigDecimal itemCost;

    @Column(nullable = false)
    private Integer totalStock;

    @Column(nullable = false)
    private Integer availableStock;

    @Column(nullable = false)
    @Builder.Default
    private Integer reservedStock = 0;

    // Used by JPA's optimistic locking if you ever want it as a fallback/second
    // layer on top of the atomic conditional UPDATE approach discussed earlier.
    @Version
    private Long version;
}
