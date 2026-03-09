package com.sv.payment.dto;

import com.sv.payment.models.GatewayType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RefundRequest(
        @NotNull(message = "Gateway is required")
        GatewayType gateway,
        @NotBlank(message = "Gateway payment ID is required")
        String gatewayPaymentId,
        @NotNull(message = "Amount is required")
        @Min(value = 1, message = "Refund amount must be greater then 0")
        Long amount,
        @NotBlank(message = "Reason is required")
        String reason

) {
}
