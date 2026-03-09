package com.sv.payment.models;

import lombok.Builder;

import java.util.Map;

@Builder
public record PaymentResult(
        boolean success,
        String gatewayOrderId,
        String gatewayPaymentId,
        String checkoutUrl,  // For redirect flows (PayPal)
        String clientSecret,  // For client-side flows (Stripe)
        String razorpayKeyId,  // Razorpay-specific for frontend
        PaymentStatus status,
        String errorCode,
        String errorMessage,
        Map<String, Object> rawResponse
) {
}
