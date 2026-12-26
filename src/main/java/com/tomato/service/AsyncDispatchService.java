package com.tomato.service;

import java.util.Comparator;
import java.util.List;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.tomato.entity.Order;
import com.tomato.entity.DeliveryPartner;
import com.tomato.repository.OrderRepository;
import com.tomato.repository.DeliveryPartnerRepository;

@Service
public class AsyncDispatchService {

    private final OrderRepository orderRepository;
    private final DeliveryPartnerRepository deliveryPartnerRepository;
    private final DeliveryOfferService deliveryOfferService;

    public AsyncDispatchService(
            OrderRepository orderRepository,
            DeliveryPartnerRepository deliveryPartnerRepository,
            DeliveryOfferService deliveryOfferService) {

        this.orderRepository = orderRepository;
        this.deliveryPartnerRepository = deliveryPartnerRepository;
        this.deliveryOfferService = deliveryOfferService;
    }

    @Async
    @Transactional
    public void dispatchOrder(Long orderId) {

        Order order = orderRepository.findById(orderId)
                .orElse(null);

        if (order == null) {
            return;
        }

        if (order.getDeliveryPartner() != null) {
            return;
        }

        Double pickupLat = order.getPickupLatitude();
        Double pickupLon = order.getPickupLongitude();

        if (pickupLat == null || pickupLon == null) {
            System.out.println(
                    "Pickup location missing for order: " + orderId);
            return;
        }

        List<DeliveryPartner> availablePartners =
                deliveryPartnerRepository.findByStatusIgnoreCase("AVAILABLE");

        DeliveryPartner nearestPartner = availablePartners.stream()
                .filter(partner -> partner.getId() != null)
                .filter(partner -> partner.getLatitude() != null
                        && partner.getLongitude() != null)
                .min(Comparator.comparingDouble(partner ->
                        calculateDistance(
                                pickupLat,
                                pickupLon,
                                partner.getLatitude(),
                                partner.getLongitude())))
                .orElse(null);

        if (nearestPartner == null) {
            System.out.println(
                    "No available rider for order: " + orderId);
            return;
        }

        deliveryOfferService.createOffer(
                orderId,
                nearestPartner.getId());

        System.out.println(
                "Delivery offer created for order " + orderId
                + " and rider " + nearestPartner.getId());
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
}