package com.tomato.service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.tomato.entity.DeliveryOffer;
import com.tomato.entity.DeliveryPartner;
import com.tomato.entity.Order;
import com.tomato.repository.DeliveryOfferRepository;
import com.tomato.repository.DeliveryPartnerRepository;
import com.tomato.repository.OrderRepository;

@Service
public class DeliveryOfferService {

    private final DeliveryOfferRepository offerRepository;
    private final OrderRepository orderRepository;
    private final DeliveryPartnerRepository partnerRepository;

    public DeliveryOfferService(
            DeliveryOfferRepository offerRepository,
            OrderRepository orderRepository,
            DeliveryPartnerRepository partnerRepository) {
        this.offerRepository = offerRepository;
        this.orderRepository = orderRepository;
        this.partnerRepository = partnerRepository;
    }

    @Transactional
    public DeliveryOffer createOffer(Long orderId, Long partnerId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (order.getDeliveryPartner() != null) {
            throw new RuntimeException("Order already assigned");
        }

        DeliveryPartner partner = partnerRepository.findById(partnerId)
                .orElseThrow(() -> new RuntimeException("Delivery partner not found"));

        if (!"AVAILABLE".equalsIgnoreCase(partner.getStatus())) {
            throw new RuntimeException("Delivery partner is not available");
        }

        return saveNewOffer(order, partner);
    }

    private DeliveryOffer saveNewOffer(
            Order order, DeliveryPartner partner) {

        DeliveryOffer offer = new DeliveryOffer();
        offer.setOrder(order);
        offer.setDeliveryPartner(partner);
        offer.setStatus("PENDING");
        offer.setOfferedAt(LocalDateTime.now());
        offer.setExpiresAt(LocalDateTime.now().plusSeconds(30));

        return offerRepository.save(offer);
    }

    @Transactional
    public DeliveryOffer acceptOffer(Long offerId) {
        DeliveryOffer offer = getOffer(offerId);

        if (!"PENDING".equalsIgnoreCase(offer.getStatus())) {
            throw new RuntimeException("Offer is not pending");
        }

        if (!LocalDateTime.now().isBefore(offer.getExpiresAt())) {
            offer.setStatus("EXPIRED");
            offerRepository.save(offer);
            sendNextOffer(offer.getOrder(), offer.getDeliveryPartner().getId());
            return offer;
        }

        Order order = offer.getOrder();

        if (order.getDeliveryPartner() != null) {
            throw new RuntimeException("Order already assigned");
        }

        DeliveryPartner partner = offer.getDeliveryPartner();

        if (!"AVAILABLE".equalsIgnoreCase(partner.getStatus())) {
            throw new RuntimeException("Delivery partner is no longer available");
        }

        offer.setStatus("ACCEPTED");
        partner.setStatus("BUSY");
        order.setDeliveryPartner(partner);

        partnerRepository.save(partner);
        orderRepository.save(order);

        return offerRepository.save(offer);
    }

    @Transactional
    public DeliveryOffer rejectOffer(Long offerId) {
        DeliveryOffer offer = getOffer(offerId);

        if (!"PENDING".equalsIgnoreCase(offer.getStatus())) {
            throw new RuntimeException("Offer is not pending");
        }

        offer.setStatus("REJECTED");
        offerRepository.save(offer);

        return sendNextOffer(
                offer.getOrder(),
                offer.getDeliveryPartner().getId());
    }

    @Transactional
    public void expireOffers() {
        List<DeliveryOffer> pendingOffers =
                offerRepository.findByStatus("PENDING");

        for (DeliveryOffer offer : pendingOffers) {
            if (!LocalDateTime.now().isBefore(offer.getExpiresAt())) {
                offer.setStatus("EXPIRED");
                offerRepository.save(offer);

                sendNextOffer(
                        offer.getOrder(),
                        offer.getDeliveryPartner().getId());
            }
        }
    }

    private DeliveryOffer sendNextOffer(
            Order order, Long previousPartnerId) {

        if (order.getDeliveryPartner() != null) {
            return null;
        }

        List<DeliveryOffer> previousOffers =
                offerRepository.findByOrderId(order.getId());

        List<Long> alreadyOfferedPartnerIds = previousOffers.stream()
                .map(offer -> offer.getDeliveryPartner().getId())
                .toList();

        Double pickupLat = order.getPickupLatitude();
        Double pickupLon = order.getPickupLongitude();

        if (pickupLat == null || pickupLon == null) {
            System.out.println("Pickup location missing for order: "
                    + order.getId());
            return null;
        }

        List<DeliveryPartner> availablePartners =
                partnerRepository.findByStatusIgnoreCase("AVAILABLE");

        DeliveryPartner nextPartner = availablePartners.stream()
                .filter(partner -> partner.getId() != null)
                .filter(partner -> !alreadyOfferedPartnerIds.contains(partner.getId()))
                .filter(partner -> partner.getLatitude() != null
                        && partner.getLongitude() != null)
                .min(Comparator.comparingDouble(partner ->
                        calculateDistance(
                                pickupLat,
                                pickupLon,
                                partner.getLatitude(),
                                partner.getLongitude())))
                .orElse(null);

        if (nextPartner == null) {
            System.out.println("No next available rider for order: "
                    + order.getId());
            return null;
        }

        return saveNewOffer(order, nextPartner);
    }

    private double calculateDistance(
            double lat1, double lon1,
            double lat2, double lon2) {

        final double EARTH_RADIUS = 6371.0;

        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);

        double a = Math.sin(latDistance / 2)
                * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1))
                * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2)
                * Math.sin(lonDistance / 2);

        double c = 2 * Math.atan2(
                Math.sqrt(a),
                Math.sqrt(1 - a));

        return EARTH_RADIUS * c;
    }

    public DeliveryOffer getOffer(Long offerId) {
        return offerRepository.findById(offerId)
                .orElseThrow(() -> new RuntimeException("Offer not found"));
    }
}