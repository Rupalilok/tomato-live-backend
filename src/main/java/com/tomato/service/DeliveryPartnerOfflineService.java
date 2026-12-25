package com.tomato.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.tomato.entity.DeliveryPartner;
import com.tomato.repository.DeliveryPartnerRepository;

@Service
public class DeliveryPartnerOfflineService {

    private final DeliveryPartnerRepository repository;

    public DeliveryPartnerOfflineService(
            DeliveryPartnerRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void markOfflinePartners() {

        LocalDateTime cutoffTime = LocalDateTime.now().minusMinutes(2);

        List<DeliveryPartner> partners =
                repository.findByStatusIgnoreCaseAndLastLocationUpdateBefore(
                        "AVAILABLE",
                        cutoffTime
                );

        for (DeliveryPartner partner : partners) {
            partner.setStatus("OFFLINE");
        }

        repository.saveAll(partners);
    }
}
