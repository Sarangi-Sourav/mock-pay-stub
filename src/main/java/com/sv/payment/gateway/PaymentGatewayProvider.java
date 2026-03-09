package com.sv.payment.gateway;

import com.sv.payment.models.GatewayType;
import com.sv.payment.models.PaymentOrder;
import com.sv.payment.models.PaymentResult;

public interface PaymentGatewayProvider {

    GatewayType getGatewayType();

    PaymentResult createOrder(PaymentOrder order);

    PaymentResult verifyPayment(String gatewayOrderId, String gatewayPaymentId, String signature);

    boolean validateWebhookSignature(String payload, String receivedSignature);

    PaymentResult refund(String gatewayPaymentId, long amount, String reason);
}
