package com.sh.shoppingCart.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "shopping_cart")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShoppingCart {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long cartId;

    // This is the OWNING side of the Customer <-> ShoppingCart relationship.
    // @JoinColumn defines the actual foreign key column: shopping_cart.customer_id.
    // FetchType.LAZY means Hibernate won't load the full Customer row just because
    // you loaded a cart — it only fetches it when you actually call getCustomer().
    // Always default to LAZY on @ManyToOne; EAGER here is a common perf mistake.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private CartStatus status = CartStatus.ACTIVE;

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime lastUpdatedAt;

    // Inverse side — mappedBy = "cart" points to the `cart` field on CartItem,
    // which is where the FK column actually lives.
    // cascade = ALL: saving/deleting a cart saves/deletes its items automatically.
    // orphanRemoval = true: removing an item from this list deletes it from the DB —
    // useful for your "remove item from cart" endpoint (cart.getItems().remove(item)).
    @OneToMany(mappedBy = "cart", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<CartItem> items = new ArrayList<>();

    // Convenience helper to keep both sides of the bidirectional relationship
    // in sync — good practice whenever you have mappedBy on one side.
    public void addItem(CartItem item) {
        items.add(item);
        item.setCart(this);
    }

    public void removeItem(CartItem item) {
        items.remove(item);
        item.setCart(null);
    }
}
