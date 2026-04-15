package com.globaldelivery.order.exception;

import com.globaldelivery.order.domain.OrderStatus;

import java.util.UUID;

public class OrderCancellationException extends RuntimeException{
    public OrderCancellationException(UUID orderId, OrderStatus currentStatus) {
        super("Order " + orderId + " cannot be cancelled. Current status: " + currentStatus);
    }
}
