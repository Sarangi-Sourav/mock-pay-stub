package com.sv.payment.controller;

import com.sv.payment.exception.PaymentException;
import com.sv.payment.gateway.PaymentGatewayProvider;
import com.sv.payment.models.GatewayType;
import com.sv.payment.models.PaymentStatus;
import com.sv.payment.repository.PaymentTransactionRepository;
import com.sv.payment.services.PaymentGatewayFactory;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;

@RestController
@Slf4j
@RequiredArgsConstructor
@RequestMapping("/api/v1/webhooks")
public class WebhookController {

    private final PaymentGatewayFactory gatewayFactory;
    private final PaymentTransactionRepository transactionRepository;

    @PostMapping("/razorpay")
    public ResponseEntity<Void> handleRazorpay(
            HttpServletRequest request,
            @RequestHeader("X-Razorpay-Signature") String signature) {

        String payload = extractRawBody(request); // read raw bytes
        PaymentGatewayProvider provider = gatewayFactory.getProvider(GatewayType.RAZORPAY);

        if (!provider.validateWebhookSignature(payload, signature)) {
            log.warn("Invalid Razorpay webhook signature received");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        // Idempotently process the event
        processWebhookEvent(payload, GatewayType.RAZORPAY);
        return ResponseEntity.ok().build();
    }

    private void processWebhookEvent(String payload, GatewayType gateway) {
        try {
            JSONObject event = new JSONObject(payload);
            String eventType = event.getString("event");
            JSONObject paymentEntity = event
                    .getJSONObject("payload")
                    .getJSONObject("payment")
                    .getJSONObject("entity");

            String orderId = paymentEntity.getString("order_id");
            String paymentId = paymentEntity.getString("id");

            PaymentStatus newStatus = switch (eventType) {
                case "payment.captured" -> PaymentStatus.SUCCESS;
                case "payment.failed"   -> PaymentStatus.FAILED;
                case "refund.processed" -> PaymentStatus.REFUNDED;
                default -> {
                    log.info("Unhandled webhook event: {}", eventType);
                    yield null;
                }
            };

            if (newStatus != null) {
                transactionRepository.findByGatewayOrderId(orderId).ifPresent(transaction -> {
                    transaction.setStatus(newStatus);
                    transaction.setGatewayPaymentId(paymentId);
                    transaction.setUpdatedAt(Instant.now());
                    transactionRepository.save(transaction);
                    log.info("Webhook updated txn {} → {}", orderId, newStatus);
                });
            }
        } catch (Exception e) {
            log.error("Webhook processing error: {}", e.getMessage(), e);
        }
    }

    private String extractRawBody(HttpServletRequest request) {
        try {
            return new String(request.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new PaymentException("Failed to read webhook body", "WEBHOOK_READ_ERROR");
        }
    }
}
