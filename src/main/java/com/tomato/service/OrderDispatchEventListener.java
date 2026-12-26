package com.tomato.service;

import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.tomato.OrderDispatchEvent;

@Component
public class OrderDispatchEventListener {

    private final AsyncDispatchService asyncDispatchService;

    public OrderDispatchEventListener(
            AsyncDispatchService asyncDispatchService) {
        this.asyncDispatchService = asyncDispatchService;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleOrderDispatch(OrderDispatchEvent event) {

        asyncDispatchService.dispatchOrder(event.getOrderId());
    }
}