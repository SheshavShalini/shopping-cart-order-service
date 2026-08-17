package com.sh.shoppingCart.repository;

import com.sh.shoppingCart.entity.CartStatus;
import com.sh.shoppingCart.entity.ShoppingCart;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ShoppingCartRepository extends JpaRepository<ShoppingCart, Long> {

    // Scoped to ACTIVE specifically — a customer may have old CHECKED_OUT or
    // EXPIRED cart rows retained for history, and those must not be reused.
    Optional<ShoppingCart> findByCustomer_CustIdAndStatus(Long custId, CartStatus status);
}
