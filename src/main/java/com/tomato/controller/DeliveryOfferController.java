package com.tomato.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.tomato.entity.DeliveryOffer;
import com.tomato.service.DeliveryOfferService;

@RestController
@RequestMapping("/api/delivery-offers")
public class DeliveryOfferController {

    private final DeliveryOfferService deliveryOfferService;

    public DeliveryOfferController(DeliveryOfferService deliveryOfferService) {
        this.deliveryOfferService = deliveryOfferService;
    }

    @PostMapping
    public ResponseEntity<DeliveryOffer> createOffer(
            @RequestParam Long orderId,
            @RequestParam Long partnerId) {

        DeliveryOffer offer =
                deliveryOfferService.createOffer(orderId, partnerId);

        return ResponseEntity.status(HttpStatus.CREATED).body(offer);
    }

    @PostMapping("/{offerId}/accept")
    public ResponseEntity<DeliveryOffer> acceptOffer(
            @PathVariable Long offerId) {

        return ResponseEntity.ok(
                deliveryOfferService.acceptOffer(offerId));
    }

    @PostMapping("/{offerId}/reject")
    public ResponseEntity<DeliveryOffer> rejectOffer(
            @PathVariable Long offerId) {

        return ResponseEntity.ok(
                deliveryOfferService.rejectOffer(offerId));
    }

    @GetMapping("/{offerId}")
    public ResponseEntity<DeliveryOffer> getOffer(
            @PathVariable Long offerId) {

        return ResponseEntity.ok(
                deliveryOfferService.getOffer(offerId));
    }
}
