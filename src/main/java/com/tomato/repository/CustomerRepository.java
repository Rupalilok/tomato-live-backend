package com.tomato.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.tomato.entity.Customer;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    boolean existsByEmail(String email);

}