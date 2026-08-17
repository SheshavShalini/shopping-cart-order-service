package com.sh.shoppingCart.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "cart_item")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CartItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long cartItemId;

    // Owning side of CartItem <-> ShoppingCart. This is the field referenced by
    // ShoppingCart's `mappedBy = "cart"` above — the names must match exactly.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cart_id", nullable = false)
    private ShoppingCart cart;

    // A SEPARATE, independent @ManyToOne to Product. A single entity can own
    // multiple foreign keys to different tables — CartItem has two FKs here:
    // one to ShoppingCart, one to Product. Each gets its own @JoinColumn.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id", nullable = false)
    private Product product;

    @Column(nullable = false)
    private Integer itemQty;

    // Price snapshot captured at add-to-cart time — deliberately NOT derived
    // live from product.getItemCost(). See design doc section 4.
    @Column(nullable = false)
    private BigDecimal itemCostSnapshot;

    // Free-form details (colour, size, selected offers) — a JSON column works
    // well here; keeping it as String for simplicity, parse/serialize in the
    // service layer with Jackson if you want structured access.
    @Column(columnDefinition = "TEXT")
    private String itemDetails;

    // Stock reservation TTL — see design doc section 3.
    private LocalDateTime reservationExpiresAt;
}
