package com.tomato.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.web.server.ResponseStatusException;

import com.tomato.entity.Order;
import com.tomato.repository.OrderRepository;
import com.tomato.service.OrderService;

@RestController
public class OrderController {

    private static final int MAX_ITEM_LENGTH = 50;

    private final OrderRepository orderRepository;
    private final OrderService orderService;

    public OrderController(
            OrderRepository orderRepository,
            OrderService orderService) {
        this.orderRepository = orderRepository;
        this.orderService = orderService;
    }

    // V1 - Create Order
    @PostMapping("/api/orders")
    public ResponseEntity<Map<String, Object>> createOrder(
            @RequestBody(required = false) Map<String, Object> request) {

        String item = validateItem(request);

        Order order = new Order(item, "PLACED");
        Order savedOrder = orderRepository.save(order);

        Map<String, Object> response = new HashMap<>();
        response.put("id", savedOrder.getId());
        response.put("item", savedOrder.getItem());
        response.put("status", savedOrder.getStatus());
        response.put("message", "Order created successfully");

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // V1 - Get Order
 // Get All Orders
    @GetMapping("/api/orders")
    public ResponseEntity<?> getAllOrders() {
        return ResponseEntity.ok(orderRepository.findAll());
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

                    if (order.getDeliveryPartner() != null) {
                        response.put("deliveryPartnerId",
                                order.getDeliveryPartner().getId());
                        response.put("deliveryPartnerName",
                                order.getDeliveryPartner().getName());
                    }

                    return ResponseEntity.ok(response);
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // V2 - Update Order
    @PutMapping("/api/orders/{id}")
    public ResponseEntity<Map<String, Object>> updateOrder(
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, Object> request) {

        String item = validateItem(request);

        return orderRepository.findById(id)
                .map(order -> {

                    order.setItem(item);
                    Order updatedOrder = orderRepository.save(order);

                    Map<String, Object> response = new HashMap<>();
                    response.put("id", updatedOrder.getId());
                    response.put("item", updatedOrder.getItem());
                    response.put("status", updatedOrder.getStatus());
                    response.put("message", "Order updated successfully");

                    return ResponseEntity.ok(response);
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // V2 - Delete Order
    @DeleteMapping("/api/orders/{id}")
    public ResponseEntity<Map<String, Object>> deleteOrder(
            @PathVariable Long id) {

        return orderRepository.findById(id)
                .map(order -> {

                    orderRepository.delete(order);

                    Map<String, Object> response = new HashMap<>();
                    response.put("message", "Order deleted successfully");
                    response.put("id", id);

                    return ResponseEntity.ok(response);
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // V5 - Assign Delivery Partner
    @PutMapping("/api/orders/{orderId}/assign/{partnerId}")
    public ResponseEntity<Map<String, Object>> assignDeliveryPartner(
            @PathVariable Long orderId,
            @PathVariable Long partnerId) {

        Order order = orderService.assignDeliveryPartner(orderId, partnerId);

        Map<String, Object> response = new HashMap<>();
        response.put("orderId", order.getId());
        response.put("item", order.getItem());
        response.put("deliveryPartnerId",
                order.getDeliveryPartner().getId());
        response.put("deliveryPartnerName",
                order.getDeliveryPartner().getName());
        response.put("message", "Delivery Partner assigned successfully");

        return ResponseEntity.ok(response);
    }

    // New - Update Order Status
    @PatchMapping("/api/orders/{id}/status")
    public ResponseEntity<Map<String, Object>> updateOrderStatus(
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, Object> request) {

        if (request == null || request.get("status") == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Order status is required");
        }

        String newStatus = request.get("status").toString()
                .trim().toUpperCase();

        Order order = orderService.updateOrderStatus(id, newStatus);

        Map<String, Object> response = new HashMap<>();
        response.put("orderId", order.getId());
        response.put("item", order.getItem());
        response.put("status", order.getStatus());
        response.put("message", "Order status updated successfully");

        return ResponseEntity.ok(response);
    }

    // Common validation
    private String validateItem(Map<String, Object> request) {

        if (request == null ||
                !request.containsKey("item") ||
                request.get("item") == null ||
                request.get("item").toString().trim().isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Item name is required");
        }

        String item = request.get("item").toString().trim();

        if (item.length() > MAX_ITEM_LENGTH) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Item name cannot exceed 50 characters");
        }

        return item;
    }
}