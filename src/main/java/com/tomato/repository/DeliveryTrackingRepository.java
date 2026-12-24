package com.tomato.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.tomato.entity.DeliveryTracking;

public interface DeliveryTrackingRepository
        extends JpaRepository<DeliveryTracking, Long> {
}
