package com.tomato;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.tomato.entity.Order;
import com.tomato.entity.DeliveryPartner;
import com.tomato.entity.DeliveryOffer;
import com.tomato.repository.OrderRepository;
import com.tomato.repository.DeliveryPartnerRepository;
import com.tomato.service.AsyncDispatchService;
import com.tomato.service.DeliveryOfferService;

@ExtendWith(MockitoExtension.class)
class AsyncDispatchServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private DeliveryPartnerRepository deliveryPartnerRepository;

    @Mock
    private DeliveryOfferService deliveryOfferService;

    @InjectMocks
    private AsyncDispatchService asyncDispatchService;

    @Test
    void shouldCreateOfferForNearestAvailablePartner() {

        Order order = new Order("Pizza", "PLACED");
        order.setId(1L);
        order.setPickupLatitude(19.0760);
        order.setPickupLongitude(72.8777);

        DeliveryPartner farPartner = new DeliveryPartner(
                "Rahul", "9876543210", "MH27AB1234", "AVAILABLE");
        farPartner.setId(10L);
        farPartner.setLatitude(19.2000);
        farPartner.setLongitude(72.9000);

        DeliveryPartner nearPartner = new DeliveryPartner(
                "Amit", "9876543211", "MH27AB5678", "AVAILABLE");
        nearPartner.setId(11L);
        nearPartner.setLatitude(19.0800);
        nearPartner.setLongitude(72.8800);

        when(orderRepository.findById(1L))
                .thenReturn(Optional.of(order));

        when(deliveryPartnerRepository.findByStatusIgnoreCase("AVAILABLE"))
                .thenReturn(List.of(farPartner, nearPartner));

        when(deliveryOfferService.createOffer(1L, 11L))
                .thenReturn(new DeliveryOffer());

        asyncDispatchService.dispatchOrder(1L);

        verify(deliveryOfferService).createOffer(1L, 11L);

        assertNull(order.getDeliveryPartner());
        assertEquals("AVAILABLE", nearPartner.getStatus());
        assertEquals("AVAILABLE", farPartner.getStatus());

        verify(orderRepository, never()).save(any(Order.class));
        verify(deliveryPartnerRepository, never())
                .save(any(DeliveryPartner.class));
    }

    @Test
    void shouldNotCreateOfferWhenNoPartnerAvailable() {

        Order order = new Order("Burger", "PLACED");
        order.setId(2L);
        order.setPickupLatitude(19.0760);
        order.setPickupLongitude(72.8777);

        when(orderRepository.findById(2L))
                .thenReturn(Optional.of(order));

        when(deliveryPartnerRepository.findByStatusIgnoreCase("AVAILABLE"))
                .thenReturn(List.of());

        asyncDispatchService.dispatchOrder(2L);

        assertNull(order.getDeliveryPartner());

        verify(deliveryOfferService, never())
                .createOffer(anyLong(), anyLong());

        verify(orderRepository, never()).save(any(Order.class));
    }
}