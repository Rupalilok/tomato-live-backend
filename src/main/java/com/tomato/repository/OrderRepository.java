package com.tomato.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.tomato.entity.Order;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByDeliveryPartnerId(Long deliveryPartnerId);

}