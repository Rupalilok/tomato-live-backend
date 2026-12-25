package com.tomato.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.tomato.entity.DeliveryOffer;

public interface DeliveryOfferRepository
        extends JpaRepository<DeliveryOffer, Long> {

    List<DeliveryOffer> findByOrderId(Long orderId);

    List<DeliveryOffer> findByStatus(String status);
}