package com.tomato.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.tomato.entity.Order;

public interface OrderRepository extends JpaRepository<Order, Long> {

}