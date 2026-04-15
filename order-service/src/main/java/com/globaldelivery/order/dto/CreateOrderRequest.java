package com.globaldelivery.order.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateOrderRequest {
    @NotNull(message = "Client ID is required")
    private UUID clientId;

    @NotBlank(message = "Pickup address is required")
    private String pickupAddress;

    @NotBlank(message = "Dropoff address is required")
    private String dropoffAddress;

    @NotNull(message = "Pickup latitude is required")
    @Min(value = -90, message = "Pickup latitude must be between -90 and 90")
    @Max(value = 90, message = "Pickup latitude must be between -90 and 90")
    private Double pickupLat;

    @NotNull(message = "Pickup longitude is required")
    @Min(value = -180, message = "Pickup longitude must be between -180 and 180")
    @Max(value = 180, message = "Pickup longitude must be between -180 and 180")
    private Double pickupLng;

    @NotNull(message = "Dropoff latitude is required")
    @Min(value = -90, message = "Dropoff latitude must be between -90 and 90")
    @Max(value = 90, message = "Dropoff latitude must be between -90 and 90")
    private Double dropoffLat;

    @NotNull(message = "Dropoff longitude is required")
    @Min(value = -180, message = "Dropoff longitude must be between -180 and 180")
    @Max(value = 180, message = "Dropoff longitude must be between -180 and 180")
    private Double dropoffLng;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Amount must be greater than 0")
    private BigDecimal amount;

    @NotBlank(message = "Currency is required")
    @Size(min = 3, max = 3, message = "Currency must be 3 characters (ex: XOF, EUR)")
    private String currency;

    @Size(max = 500, message = "Notes cannot exceed 500 characters")
    private String notes;
}
