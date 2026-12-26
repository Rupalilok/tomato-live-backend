package com.tomato.service;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.tomato.OrderDispatchEvent;
import com.tomato.entity.IdempotencyRecord;
import com.tomato.entity.Order;
import com.tomato.repository.IdempotencyRecordRepository;
import com.tomato.repository.OrderRepository;

@Service
public class OrderCreationService {

    private final OrderRepository orderRepository;
    private final IdempotencyRecordRepository idempotencyRepository;
    private final ApplicationEventPublisher eventPublisher;

    public OrderCreationService(
            OrderRepository orderRepository,
            IdempotencyRecordRepository idempotencyRepository,
            ApplicationEventPublisher eventPublisher) {

        this.orderRepository = orderRepository;
        this.idempotencyRepository = idempotencyRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public Order createOrder(String idempotencyKey, Order order) {

        order.setStatus("PLACED");

        Order savedOrder = orderRepository.saveAndFlush(order);

        IdempotencyRecord record =
                new IdempotencyRecord(
                        idempotencyKey,
                        savedOrder.getId());

        idempotencyRepository.saveAndFlush(record);

        eventPublisher.publishEvent(
                new OrderDispatchEvent(savedOrder.getId()));

        return savedOrder;
    }
}