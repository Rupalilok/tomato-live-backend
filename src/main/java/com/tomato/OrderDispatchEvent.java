package com.tomato;

public class OrderDispatchEvent {

    private final Long orderId;

    public OrderDispatchEvent(Long orderId) {
        this.orderId = orderId;
    }

    public Long getOrderId() {
        return orderId;
    }
}
