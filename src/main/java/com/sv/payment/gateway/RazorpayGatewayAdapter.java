package com.sv.payment.gateway;

import com.razorpay.*;
import com.sv.payment.config.RazorpayProperties;
import com.sv.payment.models.GatewayType;
import com.sv.payment.models.PaymentOrder;
import com.sv.payment.models.PaymentResult;
import com.sv.payment.models.PaymentStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Map;

@Component
@Slf4j
@RequiredArgsConstructor
public class RazorpayGatewayAdapter implements PaymentGatewayProvider{

    private final RazorpayClient razorpayClient;
    private final RazorpayProperties razorpayProperties;

    @Override
    public GatewayType getGatewayType() {
        return GatewayType.RAZORPAY;
    }

    @Override
    public PaymentResult createOrder(PaymentOrder order) {
        try{
            JSONObject options = new JSONObject();
            options.put("amount", order.amountInSmallestUnit());
            options.put("currency", order.currency());
            options.put("receipt", order.internalOrderId());

            JSONObject notes = new JSONObject();
            order.metadata().forEach(notes::put);
            options.put("notes", notes);

            Order razoPayOrder = razorpayClient.orders.create(options);

            return PaymentResult.builder()
                    .success(true)
                    .gatewayOrderId(razoPayOrder.get("id"))
                    .razorpayKeyId(razorpayProperties.getKeyId())
                    .status(PaymentStatus.CREATED)
                    .rawResponse(razoPayOrder.toJson().toMap())
                    .build();

        } catch (RazorpayException e) {
            log.error("Razorpay createOrder failed for order {}: {}", order.internalOrderId(), e.getMessage());
            return PaymentResult.builder()
                    .success(false)
                    .status(PaymentStatus.FAILED)
                    .errorMessage(e.getMessage())
                    .build();
        }
    }

    @Override
    public PaymentResult verifyPayment(String gatewayOrderId, String gatewayPaymentId, String signature) {
        try{
            //Always verify signature before trusting payment
            String dataToSign = gatewayOrderId + "|" + gatewayPaymentId;
            boolean valid = verifyHmacSha256(dataToSign, razorpayProperties.getKeySecret(), signature);

            if (!valid) {
                log.warn("Razorpay signature mismatch for orderId={}", gatewayOrderId);
                return PaymentResult.builder()
                        .success(false)
                        .status(PaymentStatus.FAILED)
                        .errorCode("SIGNATURE_MISMATCH")
                        .errorMessage("Payment signature verification failed")
                        .build();
            }
            // Fetch payment details from Razorpay for double confirmation
            Payment payment = razorpayClient.payments.fetch(gatewayPaymentId);
            String razorpayStatus = payment.get("status");

            PaymentStatus status = "captured".equals(razorpayStatus)
                    ? PaymentStatus.SUCCESS : PaymentStatus.FAILED;

            return PaymentResult.builder()
                    .success(status == PaymentStatus.SUCCESS)
                    .gatewayOrderId(gatewayOrderId)
                    .gatewayPaymentId(gatewayPaymentId)
                    .status(status)
                    .rawResponse(payment.toJson().toMap())
                    .build();

        } catch (RazorpayException e) {
            log.error("Razorpay verifyPayment failed: {}", e.getMessage());
            return PaymentResult.builder()
                    .success(false)
                    .status(PaymentStatus.FAILED)
                    .errorMessage(e.getMessage())
                    .build();
        }
    }

    @Override
    public boolean validateWebhookSignature(String payload, String receivedSignature) {
        return verifyHmacSha256(payload, razorpayProperties.getWebhookSecret(), receivedSignature);
    }

    @Override
    public PaymentResult refund(String gatewayPaymentId, long amount, String reason) {
        try {
            JSONObject refundRequest = new JSONObject();
            refundRequest.put("amount", amount);
            refundRequest.put("notes", new JSONObject(Map.of("reason", reason)));

            Refund refund = razorpayClient.payments.refund(gatewayPaymentId, refundRequest);
            return PaymentResult.builder()
                    .success(true)
                    .gatewayPaymentId(refund.get("id"))
                    .status(PaymentStatus.REFUNDED)
                    .rawResponse(refund.toJson().toMap())
                    .build();
        } catch (RazorpayException e) {
            log.error("Razorpay refund failed for paymentId={}: {}", gatewayPaymentId, e.getMessage());
            return PaymentResult.builder()
                    .success(false)
                    .status(PaymentStatus.FAILED)
                    .errorMessage(e.getMessage())
                    .build();
        }
    }

    private boolean verifyHmacSha256(String data, String secret, String expectedSignature) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] hash = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            String computed = HexFormat.of().formatHex(hash);
            // Constant-time comparison to prevent timing attacks
            return MessageDigest.isEqual(
                    computed.getBytes(StandardCharsets.UTF_8),
                    expectedSignature.getBytes(StandardCharsets.UTF_8)
            );
        } catch (Exception e) {
            log.error("HMAC verification error", e);
            return false;
        }
    }
}
