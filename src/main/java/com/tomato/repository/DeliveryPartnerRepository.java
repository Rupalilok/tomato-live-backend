package com.tomato.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.tomato.entity.DeliveryPartner;

public interface DeliveryPartnerRepository
        extends JpaRepository<DeliveryPartner, Long> {
}
