package com.sv.payment.dto;

import com.sv.payment.models.GatewayType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ConfirmPaymentRequest(
        @NotNull(message = "gateway is required")
        GatewayType gateway,
        @NotBlank(message = "Gateway order ID is required")
        String gatewayOrderId,
        @NotNull(message = "Gateway payment ID is required")
        String gatewayPaymentId,
        @NotBlank(message = "Signature is required")
        String signature
) {
}
