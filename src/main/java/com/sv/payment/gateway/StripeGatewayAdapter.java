package com.sv.payment.gateway;

import com.sv.payment.models.GatewayType;
import com.sv.payment.models.PaymentOrder;
import com.sv.payment.models.PaymentResult;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty("payment.stripe.secret-key")
public class StripeGatewayAdapter implements PaymentGatewayProvider{
    @Override
    public GatewayType getGatewayType() {
        return GatewayType.STRIPE;
    }

    @Override
    public PaymentResult createOrder(PaymentOrder order) {
        return null;
    }

    @Override
    public PaymentResult verifyPayment(String gatewayOrderId, String gatewayPaymentId, String signature) {
        return null;
    }

    @Override
    public boolean validateWebhookSignature(String payload, String receivedSignature) {
        return false;
    }

    @Override
    public PaymentResult refund(String gatewayPaymentId, long amount, String reason) {
        return null;
    }
}
