package com.sh.shoppingCart.repository;

import com.sh.shoppingCart.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, Long> {

    // The atomic conditional UPDATE discussed earlier. The WHERE clause
    // condition and the mutation happen in one statement — no separate
    // SELECT-then-check, so no check-then-act race condition.
    // Returns the number of rows affected: 0 means insufficient stock.
    @Modifying
    @Query("""
        UPDATE Product p
        SET p.availableStock = p.availableStock - :qty,
            p.reservedStock = p.reservedStock + :qty
        WHERE p.itemId = :itemId
          AND p.availableStock >= :qty
        """)
    int reserveStock(@Param("itemId") Long itemId, @Param("qty") Integer qty);
}
