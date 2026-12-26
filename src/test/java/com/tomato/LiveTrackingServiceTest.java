package com.tomato;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import com.tomato.entity.DeliveryPartner;
import com.tomato.entity.DeliveryTracking;
import com.tomato.entity.Order;
import com.tomato.service.LiveTrackingService;

@ExtendWith(MockitoExtension.class)
class LiveTrackingServiceTest {

    @Mock
    private SimpMessagingTemplate messagingTemplate;

    @InjectMocks
    private LiveTrackingService liveTrackingService;

    @Test
    void shouldBroadcastTrackingLocation() {

        DeliveryTracking tracking = new DeliveryTracking();

        tracking.setOrderId(1L);
        tracking.setLatitude(17.385);
        tracking.setLongitude(78.486);

        liveTrackingService.broadcastLocation(tracking);

        verify(messagingTemplate).convertAndSend(
                "/topic/order/1", tracking);
    }

    @Test
    void shouldBroadcastPartnerLocation() {

        DeliveryPartner partner = new DeliveryPartner();

        partner.setId(10L);
        partner.setLatitude(17.385);
        partner.setLongitude(78.486);

        Order order = new Order();

        order.setId(1L);
        order.setStatus("OUT_FOR_DELIVERY");
        order.setDeliveryPartner(partner);

        liveTrackingService.broadcastPartnerLocation(order);

        verify(messagingTemplate).convertAndSend(
                org.mockito.ArgumentMatchers.eq("/topic/order/1"),
                org.mockito.ArgumentMatchers.any(Map.class));
    }

    @Test
    void shouldNotBroadcastWhenPartnerLocationIsMissing() {

        Order order = new Order();

        order.setId(1L);

        liveTrackingService.broadcastPartnerLocation(order);

        verifyNoInteractions(messagingTemplate);
    }
}