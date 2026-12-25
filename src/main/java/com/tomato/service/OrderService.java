package com.tomato.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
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
    public Order assignDeliveryPartner(Long orderId, Long partnerId) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Order not found"));

        DeliveryPartner partner = deliveryPartnerRepository.findById(partnerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Delivery Partner not found"));

        order.setDeliveryPartner(partner);

        return orderRepository.save(order);
    }

    // Update Order Status with valid transitions
    public Order updateOrderStatus(Long orderId, String newStatus) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Order not found"));

        if (newStatus == null || newStatus.trim().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Order status is required");
        }

        newStatus = newStatus.trim().toUpperCase();

        String currentStatus = order.getStatus();

        boolean validTransition = false;

        if ("PLACED".equals(currentStatus)) {

            validTransition =
                    "ACCEPTED".equals(newStatus)
                    || "CANCELLED".equals(newStatus);

        } else if ("ACCEPTED".equals(currentStatus)) {

            validTransition =
                    "READY".equals(newStatus)
                    || "CANCELLED".equals(newStatus);

        } else if ("READY".equals(currentStatus)) {

            validTransition =
                    "PICKED_UP".equals(newStatus)
                    || "CANCELLED".equals(newStatus);

        } else if ("PICKED_UP".equals(currentStatus)) {

            validTransition = "DELIVERED".equals(newStatus);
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