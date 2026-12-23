package com.tomato.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.tomato.entity.DeliveryTracking;
import com.tomato.repository.DeliveryTrackingRepository;

@Service
public class DeliveryTrackingService {

    private final DeliveryTrackingRepository repository;

    public DeliveryTrackingService(DeliveryTrackingRepository repository) {
        this.repository = repository;
    }

    public DeliveryTracking createTracking(DeliveryTracking tracking) {
        tracking.setUpdatedAt(LocalDateTime.now());
        return repository.save(tracking);
    }

    public List<DeliveryTracking> getAllTracking() {
        return repository.findAll();
    }

    public DeliveryTracking getTrackingById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Tracking not found"));
    }

    public DeliveryTracking updateTracking(Long id, DeliveryTracking updatedTracking) {
        DeliveryTracking tracking = getTrackingById(id);

        tracking.setOrderId(updatedTracking.getOrderId());
        tracking.setDeliveryPartnerId(updatedTracking.getDeliveryPartnerId());
        tracking.setLatitude(updatedTracking.getLatitude());
        tracking.setLongitude(updatedTracking.getLongitude());
        tracking.setStatus(updatedTracking.getStatus());
        tracking.setUpdatedAt(LocalDateTime.now());

        return repository.save(tracking);
    }

    public void deleteTracking(Long id) {
        DeliveryTracking tracking = getTrackingById(id);
        repository.delete(tracking);
    }
}