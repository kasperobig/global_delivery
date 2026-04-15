package com.globaldelivery.order.dto;

import com.globaldelivery.order.domain.OrderStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderResponse {
    private UUID id;
    private UUID clientId;
    private UUID driverId;
    private String pickupAddress;
    private String dropoffAddress;
    private Double pickupLat;
    private Double pickupLng;
    private Double dropoffLat;
    private Double dropoffLng;
    private OrderStatus status;
    private BigDecimal amount;
    private String currency;
    private String notes;
    private Instant createdAt;
    private Instant updatedAt;
    private Instant cancelledAt;
    private Instant deliveredAt;
}
