package com.sh.shoppingCart.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "customer")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long custId;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    // Inverse side of the relationship. mappedBy = "customer" refers to the
    // `customer` field on the ShoppingCart entity below, which is where the
    // actual foreign key column lives. This side does NOT create a column —
    // it's just a convenient way to navigate customer.getCarts() in Java.
    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ShoppingCart> carts = new ArrayList<>();
}
