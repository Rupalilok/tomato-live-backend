package com.tomato.payment;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import com.tomato.repository.OrderRepository;
import com.tomato.repository.PaymentWebhookEventRepository;
import com.tomato.service.OrderService;
import com.tomato.service.PaymentWebhookService;

@ExtendWith(MockitoExtension.class)
class PaymentWebhookServiceTest {

    @Mock
    private PaymentWebhookEventRepository eventRepository;

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderService orderService;

    @InjectMocks
    private PaymentWebhookService webhookService;

    @Test
    void shouldProcessSuccessfulPayment() {

        when(eventRepository.existsByEventId("evt_101"))
                .thenReturn(false);

        when(orderRepository.existsById(1L))
                .thenReturn(true);

        when(eventRepository.saveAndFlush(any()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        boolean result = webhookService.processPayment(
                "evt_101",
                "payment.succeeded",
                1L,
                new BigDecimal("100.00"));

        assertTrue(result);

        verify(orderService).updateOrderStatus(1L, "ACCEPTED");
        verify(eventRepository).saveAndFlush(any());
    }

    @Test
    void shouldIgnoreDuplicateEvent() {

        when(eventRepository.existsByEventId("evt_101"))
                .thenReturn(true);

        boolean result = webhookService.processPayment(
                "evt_101",
                "payment.succeeded",
                1L,
                new BigDecimal("100.00"));

        assertFalse(result);

        verifyNoInteractions(orderService);
        verify(eventRepository, never()).saveAndFlush(any());
    }

    @Test
    void shouldRejectUnsupportedEventType() {

        assertThrows(ResponseStatusException.class,
                () -> webhookService.processPayment(
                        "evt_101",
                        "payment.failed",
                        1L,
                        new BigDecimal("100.00")));

        verifyNoInteractions(orderService);
    }

    @Test
    void shouldRejectZeroAmount() {

        assertThrows(ResponseStatusException.class,
                () -> webhookService.processPayment(
                        "evt_101",
                        "payment.succeeded",
                        1L,
                        BigDecimal.ZERO));

        verifyNoInteractions(orderService);
    }

    @Test
    void shouldRejectNegativeAmount() {

        assertThrows(ResponseStatusException.class,
                () -> webhookService.processPayment(
                        "evt_101",
                        "payment.succeeded",
                        1L,
                        new BigDecimal("-100.00")));

        verifyNoInteractions(orderService);
    }

    @Test
    void shouldRejectUnknownOrder() {

        when(eventRepository.existsByEventId("evt_101"))
                .thenReturn(false);

        when(orderRepository.existsById(99L))
                .thenReturn(false);

        assertThrows(ResponseStatusException.class,
                () -> webhookService.processPayment(
                        "evt_101",
                        "payment.succeeded",
                        99L,
                        new BigDecimal("100.00")));

        verifyNoInteractions(orderService);
    }

    @Test
    void shouldRejectEmptyEventId() {

        assertThrows(ResponseStatusException.class,
                () -> webhookService.processPayment(
                        "",
                        "payment.succeeded",
                        1L,
                        new BigDecimal("100.00")));

        verifyNoInteractions(orderService);
    }
}