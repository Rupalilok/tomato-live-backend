package com.tomato.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.tomato.entity.PaymentWebhookEvent;
import com.tomato.repository.PaymentWebhookEventRepository;
import com.tomato.repository.OrderRepository;

@Service
public class PaymentWebhookService {

    private final PaymentWebhookEventRepository eventRepository;
    private final OrderRepository orderRepository;
    private final OrderService orderService;

    public PaymentWebhookService(
            PaymentWebhookEventRepository eventRepository,
            OrderRepository orderRepository,
            OrderService orderService) {

        this.eventRepository = eventRepository;
        this.orderRepository = orderRepository;
        this.orderService = orderService;
    }

    @Transactional
    public boolean processPayment(
            String eventId,
            String eventType,
            Long orderId,
            BigDecimal amount) {

        if (eventId == null || eventId.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Event ID is required");
        }

        if (eventRepository.existsByEventId(eventId)) {
            return false;
        }

        if (!"payment.succeeded".equals(eventType)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Unsupported payment event");
        }

        if (orderId == null || amount == null
                || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid payment data");
        }

        if (!orderRepository.existsById(orderId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Order not found");
        }

        orderService.updateOrderStatus(orderId, "ACCEPTED");

        PaymentWebhookEvent event = new PaymentWebhookEvent(
                eventId,
                eventType,
                LocalDateTime.now());

        eventRepository.saveAndFlush(event);

        return true;
    }
}