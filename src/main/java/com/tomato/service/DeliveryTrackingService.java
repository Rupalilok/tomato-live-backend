package com.tomato.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.tomato.dto.ETAResponse;
import com.tomato.entity.DeliveryTracking;
import com.tomato.entity.DeliveryPartner;
import com.tomato.entity.Order;
import com.tomato.repository.DeliveryTrackingRepository;
import com.tomato.repository.DeliveryPartnerRepository;
import com.tomato.repository.OrderRepository;

@Service
public class DeliveryTrackingService {

    private final DeliveryTrackingRepository repository;
    private final OrderRepository orderRepository;
    private final DeliveryPartnerRepository partnerRepository;
    private final LiveTrackingService liveTrackingService;

    public DeliveryTrackingService(
            DeliveryTrackingRepository repository,
            OrderRepository orderRepository,
            DeliveryPartnerRepository partnerRepository,
            LiveTrackingService liveTrackingService) {

        this.repository = repository;
        this.orderRepository = orderRepository;
        this.partnerRepository = partnerRepository;
        this.liveTrackingService = liveTrackingService;
    }

    public DeliveryTracking createTracking(DeliveryTracking tracking) {
        tracking.setUpdatedAt(LocalDateTime.now());

        DeliveryTracking saved = repository.save(tracking);

        liveTrackingService.broadcastLocation(saved);

        return saved;
    }

    public List<DeliveryTracking> getAllTracking() {
        return repository.findAll();
    }

    public DeliveryTracking getTrackingById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Tracking not found"));
    }

    public DeliveryTracking updateTracking(
            Long id, DeliveryTracking updatedTracking) {

        DeliveryTracking tracking = getTrackingById(id);

        tracking.setOrderId(updatedTracking.getOrderId());
        tracking.setDeliveryPartnerId(
                updatedTracking.getDeliveryPartnerId());
        tracking.setLatitude(updatedTracking.getLatitude());
        tracking.setLongitude(updatedTracking.getLongitude());
        tracking.setStatus(updatedTracking.getStatus());
        tracking.setUpdatedAt(LocalDateTime.now());

        DeliveryTracking saved = repository.save(tracking);

        liveTrackingService.broadcastLocation(saved);

        return saved;
    }

    public void deleteTracking(Long id) {
        DeliveryTracking tracking = getTrackingById(id);
        repository.delete(tracking);
    }

    public ETAResponse calculateETA(Long orderId) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Order not found"));

        if (order.getDeliveryPartner() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Delivery partner not assigned");
        }

        if (order.getDeliveryLatitude() == null
                || order.getDeliveryLongitude() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Customer delivery location is missing");
        }

        DeliveryPartner partner = partnerRepository.findById(
                order.getDeliveryPartner().getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Delivery partner not found"));

        if (partner.getLatitude() == null
                || partner.getLongitude() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Delivery partner location is not available");
        }

        double distance = calculateDistance(
                partner.getLatitude(),
                partner.getLongitude(),
                order.getDeliveryLatitude(),
                order.getDeliveryLongitude());

        long minutes = (long) Math.ceil((distance / 25.0) * 60);

        LocalDateTime arrivalTime =
                LocalDateTime.now().plusMinutes(minutes);

        return new ETAResponse(
                orderId,
                Math.round(distance * 100.0) / 100.0,
                minutes,
                arrivalTime);
    }

    private double calculateDistance(
            double lat1, double lon1,
            double lat2, double lon2) {

        final int EARTH_RADIUS_KM = 6371;

        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);

        double a = Math.sin(latDistance / 2)
                * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1))
                * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2)
                * Math.sin(lonDistance / 2);

        double c = 2 * Math.atan2(
                Math.sqrt(a), Math.sqrt(1 - a));

        return EARTH_RADIUS_KM * c;
    }
}