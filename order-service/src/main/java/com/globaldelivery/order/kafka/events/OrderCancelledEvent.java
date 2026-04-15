package com.globaldelivery.order.kafka.events;

import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderCancelledEvent {
    private UUID orderId;
    private UUID clientId;
    private String reason;
    private Instant cancelledAt;
}