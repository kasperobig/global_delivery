package com.globaldelivery.order.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CancelOrderRequest {
    @NotBlank(message = "Cancellation reason is required")
    private String reason;
}
