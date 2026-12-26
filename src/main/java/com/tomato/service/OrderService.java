package com.tomato.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.tomato.entity.Order;
import com.tomato.entity.DeliveryPartner;
import com.tomato.repository.OrderRepository;
import com.tomato.repository.DeliveryPartnerRepository;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final DeliveryPartnerRepository deliveryPartnerRepository;

    public OrderService(
            OrderRepository orderRepository,
            DeliveryPartnerRepository deliveryPartnerRepository) {

        this.orderRepository = orderRepository;
        this.deliveryPartnerRepository = deliveryPartnerRepository;
    }

    // Assign Delivery Partner
    @Transactional
    public Order assignDeliveryPartner(Long orderId, Long partnerId) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Order not found"));

        DeliveryPartner partner = deliveryPartnerRepository.findById(partnerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Delivery Partner not found"));

        if (order.getDeliveryPartner() != null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Delivery Partner already assigned");
        }

        order.setDeliveryPartner(partner);

        return orderRepository.save(order);
    }

    // Update Order Status
    @Transactional
    public Order updateOrderStatus(Long orderId, String newStatus) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Order not found"));

        if (newStatus == null || newStatus.trim().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Order status is required");
        }

        String currentStatus = order.getStatus();

        if (currentStatus == null || currentStatus.trim().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Current order status is missing");
        }

        currentStatus = currentStatus.trim().toUpperCase();
        newStatus = newStatus.trim().toUpperCase();

        boolean validTransition = false;

        switch (currentStatus) {

            case "PLACED":
                validTransition =
                        "ACCEPTED".equals(newStatus)
                        || "CANCELLED".equals(newStatus);
                break;

            case "ACCEPTED":
                validTransition =
                        "READY".equals(newStatus)
                        || "CANCELLED".equals(newStatus);
                break;

            case "READY":
                validTransition =
                        "PICKED_UP".equals(newStatus)
                        || "CANCELLED".equals(newStatus);
                break;

            case "PICKED_UP":
                validTransition = "DELIVERED".equals(newStatus);
                break;

            case "DELIVERED":
            case "CANCELLED":
                validTransition = false;
                break;

            default:
                validTransition = false;
                break;
        }

        if (!validTransition) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid order status transition from "
                            + currentStatus + " to " + newStatus);
        }

        order.setStatus(newStatus);

        return orderRepository.save(order);
    }
}