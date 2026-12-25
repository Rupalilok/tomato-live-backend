
package com.tomato;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.tomato.entity.DeliveryOffer;
import com.tomato.entity.DeliveryPartner;
import com.tomato.entity.Order;
import com.tomato.repository.DeliveryOfferRepository;
import com.tomato.repository.DeliveryPartnerRepository;
import com.tomato.repository.OrderRepository;
import com.tomato.service.DeliveryOfferService;

@ExtendWith(MockitoExtension.class)
class DeliveryOfferServiceTest {

    @Mock
    private DeliveryOfferRepository offerRepository;

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private DeliveryPartnerRepository partnerRepository;

    @InjectMocks
    private DeliveryOfferService deliveryOfferService;

    private Order createOrder() {
        Order order = new Order("Pizza", "PLACED");
        order.setId(1L);
        order.setPickupLatitude(19.0760);
        order.setPickupLongitude(72.8777);
        return order;
    }

    private DeliveryPartner createPartner(
            Long id, String name, double latitude, double longitude) {
        DeliveryPartner partner = new DeliveryPartner(
                name, "9876543210", "MH27AB1234", "AVAILABLE");
        partner.setId(id);
        partner.setLatitude(latitude);
        partner.setLongitude(longitude);
        return partner;
    }

    @Test
    void shouldCreateOfferForAvailablePartner() {

        Order order = createOrder();
        DeliveryPartner partner =
                createPartner(10L, "Rahul", 19.0800, 72.8800);

        when(orderRepository.findById(1L))
                .thenReturn(Optional.of(order));
        when(partnerRepository.findById(10L))
                .thenReturn(Optional.of(partner));
        when(offerRepository.save(any(DeliveryOffer.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        DeliveryOffer offer =
                deliveryOfferService.createOffer(1L, 10L);

        assertEquals("PENDING", offer.getStatus());
        assertEquals(order, offer.getOrder());
        assertEquals(partner, offer.getDeliveryPartner());
        assertNotNull(offer.getExpiresAt());
        assertTrue(offer.getExpiresAt().isAfter(offer.getOfferedAt()));
    }

    @Test
    void shouldSendNextOfferWhenPreviousOfferIsRejected() {

        Order order = createOrder();

        DeliveryPartner firstPartner =
                createPartner(10L, "Rahul", 19.0800, 72.8800);
        DeliveryPartner secondPartner =
                createPartner(11L, "Amit", 19.0900, 72.8900);

        DeliveryOffer rejectedOffer = new DeliveryOffer();
        rejectedOffer.setOrder(order);
        rejectedOffer.setDeliveryPartner(firstPartner);
        rejectedOffer.setStatus("PENDING");
        rejectedOffer.setOfferedAt(LocalDateTime.now());
        rejectedOffer.setExpiresAt(LocalDateTime.now().plusSeconds(30));

        when(offerRepository.findById(1L))
                .thenReturn(Optional.of(rejectedOffer));
        when(offerRepository.findByOrderId(1L))
                .thenReturn(List.of(rejectedOffer));
        when(partnerRepository.findByStatusIgnoreCase("AVAILABLE"))
                .thenReturn(List.of(firstPartner, secondPartner));
        when(offerRepository.save(any(DeliveryOffer.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        DeliveryOffer nextOffer =
                deliveryOfferService.rejectOffer(1L);

        assertEquals("REJECTED", rejectedOffer.getStatus());
        assertNotNull(nextOffer);
        assertEquals(secondPartner, nextOffer.getDeliveryPartner());
        assertEquals("PENDING", nextOffer.getStatus());
    }

    @Test
    void shouldExpireOfferAndSendNextOffer() {

        Order order = createOrder();

        DeliveryPartner firstPartner =
                createPartner(10L, "Rahul", 19.0800, 72.8800);
        DeliveryPartner secondPartner =
                createPartner(11L, "Amit", 19.0900, 72.8900);

        DeliveryOffer expiredOffer = new DeliveryOffer();
        expiredOffer.setOrder(order);
        expiredOffer.setDeliveryPartner(firstPartner);
        expiredOffer.setStatus("PENDING");
        expiredOffer.setOfferedAt(LocalDateTime.now().minusMinutes(2));
        expiredOffer.setExpiresAt(LocalDateTime.now().minusSeconds(30));

        when(offerRepository.findByStatus("PENDING"))
                .thenReturn(List.of(expiredOffer));
        when(offerRepository.findByOrderId(1L))
                .thenReturn(List.of(expiredOffer));
        when(partnerRepository.findByStatusIgnoreCase("AVAILABLE"))
                .thenReturn(List.of(firstPartner, secondPartner));
        when(offerRepository.save(any(DeliveryOffer.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        deliveryOfferService.expireOffers();

        assertEquals("EXPIRED", expiredOffer.getStatus());

        verify(offerRepository, times(2))
                .save(any(DeliveryOffer.class));
    }
}
