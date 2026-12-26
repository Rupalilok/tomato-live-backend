package com.tomato.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.tomato.entity.DeliveryPartner;
import com.tomato.service.DeliveryPartnerService;

@RestController
@RequestMapping("/api/delivery-partners")
public class DeliveryPartnerController {

    private final DeliveryPartnerService service;

    public DeliveryPartnerController(DeliveryPartnerService service) {
        this.service = service;
    }

    @PostMapping
    public DeliveryPartner createPartner(@RequestBody DeliveryPartner partner) {
        return service.createPartner(partner);
    }

    @GetMapping
    public List<DeliveryPartner> getAllPartners() {
        return service.getAllPartners();
    }

    @GetMapping("/{id}")
    public DeliveryPartner getPartnerById(@PathVariable Long id) {
        return service.getPartnerById(id);
    }

    @PutMapping("/{id}")
    public DeliveryPartner updatePartner(
            @PathVariable Long id,
            @RequestBody DeliveryPartner partner) {
        return service.updatePartner(id, partner);
    }

    @PutMapping("/{id}/location")
    public DeliveryPartner updateLocation(
            @PathVariable Long id,
            @RequestParam Double latitude,
            @RequestParam Double longitude) {
        return service.updateLocation(id, latitude, longitude);
    }

    @DeleteMapping("/{id}")
    public String deletePartner(@PathVariable Long id) {
        service.deletePartner(id);
        return "Delivery Partner deleted successfully";
    }
}