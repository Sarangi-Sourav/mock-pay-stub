package com.sv.payment.controller;


import com.sv.payment.dto.ConfirmPaymentRequest;
import com.sv.payment.dto.InitiatePaymentRequest;
import com.sv.payment.dto.RefundRequest;
import com.sv.payment.models.PaymentOrder;
import com.sv.payment.models.PaymentResult;
import com.sv.payment.services.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@Slf4j
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:63342")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/initiate")
    public ResponseEntity<PaymentResult> initiatePayment(
            @Valid @RequestBody InitiatePaymentRequest request) {

        PaymentOrder order = PaymentOrder.builder()
                .internalOrderId(UUID.randomUUID().toString())
                .amountInSmallestUnit(request.amount())
                .currency(request.currency())
                .customerEmail(request.email())
                .preferredGateway(request.gateway())
                .description(request.description())
                .metadata(request.metadata() != null ? request.metadata() : Map.of())
                .build();

        return ResponseEntity.ok(paymentService.initiatePayment(order));
    }

    @PostMapping("/confirm")
    public ResponseEntity<PaymentResult> confirmPayment(
            @Valid @RequestBody ConfirmPaymentRequest request) {

        return ResponseEntity.ok(paymentService.confirmPayment(
                request.gateway(),
                request.gatewayOrderId(),
                request.gatewayPaymentId(),
                request.signature()
        ));
    }

    @PostMapping("/refund")
    public ResponseEntity<PaymentResult> refund(
            @Valid @RequestBody RefundRequest request) {

        return ResponseEntity.ok(paymentService.processRefund(
                request.gatewayPaymentId(),
                request.amount(),
                request.reason(),
                request.gateway()
        ));
    }
}
