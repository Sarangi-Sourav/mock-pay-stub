package com.sv.payment.models;

import lombok.Builder;

import java.util.Map;

@Builder
public record PaymentOrder(
        String internalOrderId,  // DB order ID
        long amountInSmallestUnit,  // Paisa for INR, cents for USD
        String currency,
        String customerEmail,
        String customerPhone,
        String description,
        GatewayType preferredGateway,
        Map<String, String> metadata   // Flexible key-value for gateway notes
) {
}
