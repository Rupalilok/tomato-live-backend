package com.tomato.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.tomato.entity.DeliveryPartner;
import com.tomato.repository.DeliveryPartnerRepository;

@Service
public class DeliveryPartnerService {

    private final DeliveryPartnerRepository repository;

    public DeliveryPartnerService(DeliveryPartnerRepository repository) {
        this.repository = repository;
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
                        HttpStatus.NOT_FOUND, "Delivery Partner not found"));
    }

    public DeliveryPartner updatePartner(Long id, DeliveryPartner updatedPartner) {
        DeliveryPartner partner = getPartnerById(id);

        partner.setName(updatedPartner.getName());
        partner.setPhone(updatedPartner.getPhone());
        partner.setVehicleNumber(updatedPartner.getVehicleNumber());
        partner.setStatus(updatedPartner.getStatus());

        return repository.save(partner);
    }

    public void deletePartner(Long id) {
        DeliveryPartner partner = getPartnerById(id);
        repository.delete(partner);
    }
}