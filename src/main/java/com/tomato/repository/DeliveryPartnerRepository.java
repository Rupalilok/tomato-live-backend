package com.tomato.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.tomato.entity.DeliveryPartner;

@Repository
public interface DeliveryPartnerRepository
        extends JpaRepository<DeliveryPartner, Long> {

    List<DeliveryPartner> findByStatusIgnoreCase(String status);

    List<DeliveryPartner> findByStatusIgnoreCaseAndLastLocationUpdateBefore(
            String status,
            LocalDateTime time
    );
}