package com.tomato.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.tomato.entity.Order;
import com.tomato.repository.OrderRepository;

@RestController
public class OrderController {

    private static final int MAX_ITEM_LENGTH = 50;

    private final OrderRepository orderRepository;

    public OrderController(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @PostMapping("/api/orders")
    public ResponseEntity<Map<String, Object>> createOrder(
            @RequestBody(required = false) Map<String, Object> request) {

        if (request == null ||
                !request.containsKey("item") ||
                request.get("item") == null ||
                request.get("item").toString().trim().isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Item name is required"
            );
        }

        String item = request.get("item").toString().trim();

        if (item.length() > MAX_ITEM_LENGTH) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Item name cannot exceed 50 characters"
            );
        }

        Order order = new Order(item, "PLACED");

        Order savedOrder = orderRepository.save(order);

        Map<String, Object> response = new HashMap<>();
        response.put("id", savedOrder.getId());
        response.put("item", savedOrder.getItem());
        response.put("status", savedOrder.getStatus());
        response.put("message", "Order created successfully");

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/api/orders/{id}")
    public ResponseEntity<Map<String, Object>> getOrder(
            @PathVariable Long id) {

        return orderRepository.findById(id)
                .map(order -> {

                    Map<String, Object> response = new HashMap<>();

                    response.put("id", order.getId());
                    response.put("item", order.getItem());
                    response.put("status", order.getStatus());

                    return ResponseEntity.ok(response);
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}