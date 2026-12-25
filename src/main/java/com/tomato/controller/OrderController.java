package com.tomato.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import com.tomato.entity.Order;
import com.tomato.entity.IdempotencyRecord;
import com.tomato.repository.OrderRepository;
import com.tomato.repository.IdempotencyRecordRepository;
import com.tomato.service.OrderService;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderRepository orderRepository;
    private final OrderService orderService;
    private final IdempotencyRecordRepository idempotencyRepository;

    public OrderController(
            OrderRepository orderRepository,
            OrderService orderService,
            IdempotencyRecordRepository idempotencyRepository) {

        this.orderRepository = orderRepository;
        this.orderService = orderService;
        this.idempotencyRepository = idempotencyRepository;
    }

    // Create Order with Idempotency-Key
    @PostMapping
    @Transactional
    public ResponseEntity<Order> createOrder(
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @RequestBody Order order) {

        if (idempotencyKey == null || idempotencyKey.trim().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Idempotency-Key is required");
        }

        idempotencyKey = idempotencyKey.trim();

        if (idempotencyKey.length() > 255) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Idempotency-Key must not exceed 255 characters");
        }

        var existingRecord = idempotencyRepository
                .findByIdempotencyKey(idempotencyKey);

        if (existingRecord.isPresent()) {

            Order existingOrder = orderRepository
                    .findById(existingRecord.get().getOrderId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Order not found"));

            return ResponseEntity.ok(existingOrder);
        }

        if (order.getItem() == null
                || order.getItem().trim().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Item is required");
        }

        if (order.getItem().length() > 50) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Item must not exceed 50 characters");
        }

        order.setStatus("PLACED");

        Order savedOrder = orderRepository.save(order);

        IdempotencyRecord record =
                new IdempotencyRecord(idempotencyKey, savedOrder.getId());

        idempotencyRepository.save(record);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(savedOrder);
    }

    // Get all orders
    @GetMapping
    public ResponseEntity<?> getAllOrders() {
        return ResponseEntity.ok(orderRepository.findAll());
    }

    // Get order by ID
    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrderById(@PathVariable Long id) {

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Order not found"));

        return ResponseEntity.ok(order);
    }

    // Update order
    @PutMapping("/{id}")
    public ResponseEntity<Order> updateOrder(
            @PathVariable Long id,
            @RequestBody Order updatedOrder) {

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Order not found"));

        if (updatedOrder.getItem() == null
                || updatedOrder.getItem().trim().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Item is required");
        }

        if (updatedOrder.getItem().length() > 50) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Item must not exceed 50 characters");
        }

        order.setItem(updatedOrder.getItem());

        return ResponseEntity.ok(orderRepository.save(order));
    }

    // Delete order
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteOrder(@PathVariable Long id) {

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Order not found"));

        orderRepository.delete(order);

        return ResponseEntity.ok("Order deleted successfully");
    }

    // Assign Delivery Partner
    @PutMapping("/{orderId}/assign/{partnerId}")
    public ResponseEntity<Map<String, Object>> assignDeliveryPartner(
            @PathVariable Long orderId,
            @PathVariable Long partnerId) {

        Order order = orderService.assignDeliveryPartner(orderId, partnerId);

        Map<String, Object> response = new HashMap<>();
        response.put("orderId", order.getId());
        response.put("deliveryPartnerId", order.getDeliveryPartner().getId());
        response.put("deliveryPartnerName", order.getDeliveryPartner().getName());

        return ResponseEntity.ok(response);
    }

    // Update Order Status
    @PatchMapping("/{id}/status")
    public ResponseEntity<Order> updateOrderStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {

        Order updatedOrder = orderService.updateOrderStatus(
                id, request.get("status"));

        return ResponseEntity.ok(updatedOrder);
    }
}