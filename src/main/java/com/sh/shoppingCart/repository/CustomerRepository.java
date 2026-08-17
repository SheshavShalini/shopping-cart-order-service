package com.sh.shoppingCart.repository;


import com.sh.shoppingCart.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
}
