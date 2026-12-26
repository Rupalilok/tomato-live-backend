package com.tomato.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class DeliveryOfferScheduler {

    private final DeliveryOfferService deliveryOfferService;
    private final DeliveryPartnerOfflineService offlineService;

    public DeliveryOfferScheduler(
            DeliveryOfferService deliveryOfferService,
            DeliveryPartnerOfflineService offlineService) {

        this.deliveryOfferService = deliveryOfferService;
        this.offlineService = offlineService;
    }

    // Check expired delivery offers every 5 seconds
    @Scheduled(fixedRate = 5000)
    public void checkExpiredOffers() {
        deliveryOfferService.expireOffers();
    }

    // Mark inactive delivery partners offline every 30 seconds
    @Scheduled(fixedRate = 30000)
    public void checkOfflinePartners() {
        offlineService.markOfflinePartners();
    }
}