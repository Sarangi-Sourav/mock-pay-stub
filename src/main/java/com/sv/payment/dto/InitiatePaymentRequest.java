package com.sv.payment.dto;

import com.sv.payment.models.GatewayType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.util.Map;

@Builder
public record InitiatePaymentRequest(
        @NotNull(message = "Amount is required")
        @Min(value = 1, message = "Amount must be greater than 0")
        Long amount,
        @NotBlank(message = "Currency is required")
        String currency,
        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        String email,
        @NotNull(message = "Gateway is required")
        GatewayType gateway,
        String description,
        Map<String, String> metadata
) {
}
