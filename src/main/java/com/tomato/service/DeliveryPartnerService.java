package com.tomato.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.tomato.entity.DeliveryPartner;
import com.tomato.entity.Order;
import com.tomato.repository.DeliveryPartnerRepository;
import com.tomato.repository.OrderRepository;

@Service
public class DeliveryPartnerService {

    private final DeliveryPartnerRepository repository;
    private final OrderRepository orderRepository;
    private final LiveTrackingService liveTrackingService;

    public DeliveryPartnerService(
            DeliveryPartnerRepository repository,
            OrderRepository orderRepository,
            LiveTrackingService liveTrackingService) {

        this.repository = repository;
        this.orderRepository = orderRepository;
        this.liveTrackingService = liveTrackingService;
    }

    public DeliveryPartner createPartner(DeliveryPartner partner) {
        return repository.save(partner);
    }

    public List<DeliveryPartner> getAllPartners() {
        return repository.findAll();
    }

    public DeliveryPartner getPartnerById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Delivery Partner not found"));
    }

    public DeliveryPartner updatePartner(
            Long id, DeliveryPartner updatedPartner) {

        DeliveryPartner partner = getPartnerById(id);

        partner.setName(updatedPartner.getName());
        partner.setPhone(updatedPartner.getPhone());
        partner.setVehicleNumber(updatedPartner.getVehicleNumber());
        partner.setStatus(updatedPartner.getStatus());

        return repository.save(partner);
    }

    @Transactional
    public DeliveryPartner updateLocation(
            Long id, Double latitude, Double longitude) {

        if (latitude == null || longitude == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Latitude and longitude are required");
        }

        if (latitude < -90 || latitude > 90
                || longitude < -180 || longitude > 180) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid latitude or longitude");
        }

        DeliveryPartner partner = getPartnerById(id);

        partner.setLatitude(latitude);
        partner.setLongitude(longitude);
        partner.setLastLocationUpdate(LocalDateTime.now());

        DeliveryPartner savedPartner = repository.save(partner);

        List<Order> assignedOrders =
                orderRepository.findByDeliveryPartnerId(id);

        for (Order order : assignedOrders) {
            liveTrackingService.broadcastPartnerLocation(order);
        }

        return savedPartner;
    }

    public void deletePartner(Long id) {
        DeliveryPartner partner = getPartnerById(id);
        repository.delete(partner);
    }
}