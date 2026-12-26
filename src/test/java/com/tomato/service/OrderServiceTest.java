package com.tomato.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import com.tomato.entity.Order;
import com.tomato.entity.DeliveryPartner;
import com.tomato.repository.OrderRepository;
import com.tomato.repository.DeliveryPartnerRepository;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private DeliveryPartnerRepository deliveryPartnerRepository;

    @InjectMocks
    private OrderService orderService;

    private Order order;

    @BeforeEach
    void setUp() {
        order = new Order("Pizza", "PLACED");
        order.setId(1L);
    }

    @Test
    void shouldMovePlacedToAccepted() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenAnswer(i -> i.getArgument(0));

        Order result = orderService.updateOrderStatus(1L, "ACCEPTED");

        assertEquals("ACCEPTED", result.getStatus());
    }

    @Test
    void shouldMoveAcceptedToReady() {
        order.setStatus("ACCEPTED");
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenAnswer(i -> i.getArgument(0));

        Order result = orderService.updateOrderStatus(1L, "READY");

        assertEquals("READY", result.getStatus());
    }

    @Test
    void shouldMoveReadyToPickedUp() {
        order.setStatus("READY");
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenAnswer(i -> i.getArgument(0));

        Order result = orderService.updateOrderStatus(1L, "PICKED_UP");

        assertEquals("PICKED_UP", result.getStatus());
    }

    @Test
    void shouldMovePickedUpToDelivered() {
        order.setStatus("PICKED_UP");
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenAnswer(i -> i.getArgument(0));

        Order result = orderService.updateOrderStatus(1L, "DELIVERED");

        assertEquals("DELIVERED", result.getStatus());
    }

    @Test
    void shouldAllowCancellationBeforePickup() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenAnswer(i -> i.getArgument(0));

        Order result = orderService.updateOrderStatus(1L, "CANCELLED");

        assertEquals("CANCELLED", result.getStatus());
    }

    @Test
    void shouldRejectInvalidTransition() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        assertThrows(ResponseStatusException.class,
                () -> orderService.updateOrderStatus(1L, "DELIVERED"));

        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void shouldRejectTransitionAfterDelivered() {
        order.setStatus("DELIVERED");
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        assertThrows(ResponseStatusException.class,
                () -> orderService.updateOrderStatus(1L, "CANCELLED"));

        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void shouldRejectEmptyStatus() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        assertThrows(ResponseStatusException.class,
                () -> orderService.updateOrderStatus(1L, " "));

        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void shouldReturnNotFoundForMissingOrder() {
        when(orderRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class,
                () -> orderService.updateOrderStatus(1L, "ACCEPTED"));
    }

    @Test
    void shouldAssignDeliveryPartner() {
        DeliveryPartner partner = new DeliveryPartner();

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(deliveryPartnerRepository.findById(10L)).thenReturn(Optional.of(partner));
        when(orderRepository.save(any(Order.class))).thenAnswer(i -> i.getArgument(0));

        Order result = orderService.assignDeliveryPartner(1L, 10L);

        assertSame(partner, result.getDeliveryPartner());
    }
}