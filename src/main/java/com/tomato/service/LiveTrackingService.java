package com.tomato.service;

import java.util.HashMap;
import java.util.Map;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import com.tomato.entity.DeliveryTracking;
import com.tomato.entity.Order;
import com.tomato.entity.DeliveryPartner;

@Service
public class LiveTrackingService {

    private final SimpMessagingTemplate messagingTemplate;

    public LiveTrackingService(
            SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void broadcastLocation(DeliveryTracking tracking) {

        messagingTemplate.convertAndSend(
                "/topic/order/" + tracking.getOrderId(),
                tracking
        );
    }

    public void broadcastPartnerLocation(Order order) {

        DeliveryPartner partner = order.getDeliveryPartner();

        if (partner == null
                || partner.getLatitude() == null
                || partner.getLongitude() == null) {
            return;
        }

        Map<String, Object> location = new HashMap<>();

        location.put("orderId", order.getId());
        location.put("deliveryPartnerId", partner.getId());
        location.put("latitude", partner.getLatitude());
        location.put("longitude", partner.getLongitude());
        location.put("status", order.getStatus());
        location.put("updatedAt", partner.getLastLocationUpdate());

        messagingTemplate.convertAndSend(
                "/topic/order/" + order.getId(),
                location
        );
    }
}