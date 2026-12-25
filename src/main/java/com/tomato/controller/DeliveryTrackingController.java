package com.tomato.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.tomato.dto.ETAResponse;
import com.tomato.entity.DeliveryTracking;
import com.tomato.service.DeliveryTrackingService;

@RestController
@RequestMapping("/api/delivery-tracking")
public class DeliveryTrackingController {

    private final DeliveryTrackingService service;

    public DeliveryTrackingController(DeliveryTrackingService service) {
        this.service = service;
    }

    @PostMapping
    public DeliveryTracking createTracking(
            @RequestBody DeliveryTracking tracking) {
        return service.createTracking(tracking);
    }

    @GetMapping
    public List<DeliveryTracking> getAllTracking() {
        return service.getAllTracking();
    }

    @GetMapping("/{id}")
    public DeliveryTracking getTrackingById(@PathVariable Long id) {
        return service.getTrackingById(id);
    }

    @PutMapping("/{id}")
    public DeliveryTracking updateTracking(
            @PathVariable Long id,
            @RequestBody DeliveryTracking tracking) {
        return service.updateTracking(id, tracking);
    }

    @DeleteMapping("/{id}")
    public String deleteTracking(@PathVariable Long id) {
        service.deleteTracking(id);
        return "Tracking deleted successfully";
    }

    // Calculate estimated delivery time
    @GetMapping("/order/{orderId}/eta")
    public ETAResponse calculateETA(@PathVariable Long orderId) {
        return service.calculateETA(orderId);
    }
}